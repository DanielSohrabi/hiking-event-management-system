package seg3102.carhms.domain.hikemanagement.entities

import seg3102.carhms.domain.common.DomainEvent
import seg3102.carhms.domain.hikemanagement.events.HikeEvent
import seg3102.carhms.domain.hikemanagement.events.HikeBecameFull
import seg3102.carhms.domain.hikemanagement.events.SignUpCreated
import seg3102.carhms.domain.hikemanagement.factories.SignUpFactory
import seg3102.carhms.domain.hikemanagement.valueobjects.Cancellation
import seg3102.carhms.domain.hikemanagement.valueobjects.HikeSchedule
import seg3102.carhms.domain.hikemanagement.valueobjects.MeetingPoint
import java.time.LocalDateTime
import java.util.UUID

class Hike(
    val id: UUID,
    val creatorId: UUID,
    val trailId: UUID,
    var title: String,
    var description: String,
    var capacity: Int,
    var difficulty: String,
    var schedule: HikeSchedule,
    var meetingPoint: MeetingPoint,
    var status: HikeStatus = HikeStatus.OPEN,
    private val signUps: MutableList<SignUp> = mutableListOf(),
    var cancellation: Cancellation? = null
) {
    val remainingSpots: Int
        get() = capacity - signUps.count { it.status == SignUpStatus.CONFIRMED }

    fun snapshotSignUps(): List<SignUp> = signUps.toList()

    fun confirmedSignUps(): List<SignUp> =
        signUps.filter { it.status == SignUpStatus.CONFIRMED }.toList()

    fun getWaitlistPosition(signUpId: UUID): Int? {
        val signUp = signUps.find { it.id == signUpId } ?: return null
        if (signUp.status != SignUpStatus.WAITLISTED) return null
        return signUps
            .filter { it.status == SignUpStatus.WAITLISTED }
            .sortedBy { it.joinedAt }
            .indexOf(signUp)
            .let { if (it >= 0) it + 1 else null }
    }

    fun cancel(userId: UUID, reason: String, now: LocalDateTime): List<HikeEvent> {
        require(now < schedule.startDate && status != HikeStatus.CANCELLED) { "Hike cannot be cancelled" }
        require(reason.isNotBlank()) { "Cancellation reason is required" }
        val details = Cancellation(userId, reason, now)
        val events = mutableListOf<HikeEvent>()
        signUps.filter { it.status != SignUpStatus.CANCELLED }.forEach {
            it.cancel()
            events.add(HikeEvent(id, "SignUpCancelled", now, userId, it.id, it.hikerId))
        }
        status = HikeStatus.CANCELLED
        cancellation = details
        events.add(HikeEvent(id, "HikeCancelled", now, userId))
        return events
    }

    fun closeHike() {
        require(status == HikeStatus.OPEN || status == HikeStatus.FULL) {
            "Only open or full hikes can be closed"
        }
        status = HikeStatus.CLOSED
    }

    fun addSignUp(
        hikerId: UUID,
        factory: SignUpFactory,
        joinedAt: LocalDateTime = LocalDateTime.now()
    ): SignUp {
        require(status == HikeStatus.OPEN || status == HikeStatus.FULL) {
            "Hikers can only sign up for open or full hikes"
        }
        require(signUps.none {
            it.hikerId == hikerId &&
                (it.status == SignUpStatus.CONFIRMED || it.status == SignUpStatus.WAITLISTED)
        }) {
            "Hiker is already signed up for this hike"
        }

        val signUpStatus = if (remainingSpots > 0) {
            SignUpStatus.CONFIRMED
        } else {
            SignUpStatus.WAITLISTED
        }
        val signUp = factory.create(hikerId, joinedAt, signUpStatus)
        signUps.add(signUp)

        return signUp
    }

    fun updateStatusFull() {
        if (remainingSpots == 0) {
            status = HikeStatus.FULL
        }
    }

    fun inspectStateChanges(
        signUp: SignUp,
        wasFull: Boolean,
        occurredOn: LocalDateTime = LocalDateTime.now()
    ): List<DomainEvent> {
        val events = mutableListOf<DomainEvent>(
            SignUpCreated(
                id = UUID.randomUUID(),
                occurredOn = occurredOn,
                hikeId = id,
                signUpId = signUp.id,
                hikerId = signUp.hikerId,
                status = signUp.status
            )
        )
        if (!wasFull && status == HikeStatus.FULL) {
            events.add(HikeBecameFull(UUID.randomUUID(), occurredOn, id))
        }
        return events
    }

    fun processSignUp(
        hikerId: UUID,
        factory: SignUpFactory,
        joinedAt: LocalDateTime = LocalDateTime.now()
    ): SignUp {
        val signUp = addSignUp(hikerId, factory, joinedAt)
        updateStatusFull()
        return signUp
    }

    fun cancelSignUp(signUpId: UUID): UUID? {
        val targetSignUp = signUps.find { it.id == signUpId } ?: return null
        if (targetSignUp.status == SignUpStatus.CANCELLED) return null

        val wasConfirmed = targetSignUp.status == SignUpStatus.CONFIRMED
        targetSignUp.cancel()

        var promotedId: UUID? = null
        if (wasConfirmed) {
            val nextWaitlisted = signUps
                .filter { it.status == SignUpStatus.WAITLISTED }
                .minByOrNull { it.joinedAt }

            if (nextWaitlisted != null) {
                nextWaitlisted.status = SignUpStatus.CONFIRMED
                promotedId = nextWaitlisted.id
            } else {
                status = HikeStatus.OPEN
            }
        }

        return promotedId
    }

    fun getSignUpStatus(signUpId: UUID): SignUpStatus? {
        return signUps.find { it.id == signUpId }?.status
    }
}

enum class HikeStatus { OPEN, FULL, CLOSED, CANCELLED }
