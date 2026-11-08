package seg3102.carhms.domain.hikemanagement.entities

import seg3102.carhms.domain.hikemanagement.events.HikeEvent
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
    val signUps: MutableList<SignUp> = mutableListOf(),
    var cancellation: Cancellation? = null
) {
    val remainingSpots: Int
        get() = capacity - signUps.count { it.status == SignUpStatus.CONFIRMED }

    fun cancel(userId: UUID, reason: String, now: LocalDateTime): List<HikeEvent> {
        TODO("Not yet implemented")
    }

    fun closeHike() {
        status = HikeStatus.CLOSED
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
