package seg3102.carhms.domain.hikemanagement.facade.impl

import seg3102.carhms.application.dtos.queries.HikeQueryDto
import seg3102.carhms.application.dtos.queries.SkillLevel
import seg3102.carhms.application.services.DomainEventEmitter
import seg3102.carhms.domain.hikemanagement.entities.Hike
import seg3102.carhms.domain.hikemanagement.entities.HikeStatus
import seg3102.carhms.domain.hikemanagement.entities.SignUpStatus
import seg3102.carhms.domain.hikemanagement.entities.SignUp
import seg3102.carhms.domain.hikemanagement.events.CancelledSignUp
import seg3102.carhms.domain.hikemanagement.events.HikeClosed
import seg3102.carhms.domain.hikemanagement.events.SignUpPromoted
import seg3102.carhms.domain.hikemanagement.facade.HikeFacade
import seg3102.carhms.domain.hikemanagement.repositories.HikeRepository
import seg3102.carhms.domain.hikemanagement.events.HikeEvent
import seg3102.carhms.domain.hikemanagement.factories.HikeFactory
import seg3102.carhms.domain.hikemanagement.factories.SignUpFactory
import seg3102.carhms.domain.hikemanagement.valueobjects.HikeSpecification
import java.time.LocalDateTime
import java.util.UUID

class HikeFacadeImpl(
    private val hikeRepository: HikeRepository,
    private val eventEmitter: DomainEventEmitter,
    private val factory: HikeFactory,
    private val signUpFactory: SignUpFactory
) : HikeFacade {
    override fun create(specification: HikeSpecification, now: LocalDateTime): UUID {
        require(specification.schedule.registrationDeadline > now) { "Registration must still be open" }
        val hike = factory.create(specification)
        hikeRepository.save(hike)
        eventEmitter.emit(HikeEvent(hike.id, "HikeCreated", now, hike.creatorId))
        return hike.id
    }

    override fun cancel(id: UUID, userId: UUID, isAdministrator: Boolean, reason: String, now: LocalDateTime): List<UUID> {
        val hike = requireNotNull(hikeRepository.find(id)) { "Unknown hike" }
        check(isAdministrator || hike.creatorId == userId) { "Access denied" }
        val changes = hike.cancel(userId, reason, now)
        hikeRepository.save(hike)
        changes.forEach(eventEmitter::emit)
        return changes.mapNotNull { it.hikerId }.distinct()
    }


    override fun getHike(hikeId: UUID): Hike? = hikeRepository.find(hikeId)

    override fun getAllHikes(): List<Hike> = hikeRepository.findAll()

    override fun validateHike(hikeId: UUID): Pair<HikeStatus, String>? {
        val hike = hikeRepository.find(hikeId) ?: return null
        return hike.status to hike.difficulty
    }

    override fun getHikeStatus(hikeId: UUID): HikeStatus? {
        val hike = hikeRepository.find(hikeId) ?: return null
        return hike.status
    }

    override fun getSignUpStatus(hikeId: UUID, signUpId: UUID): SignUpStatus? {
        val hike = hikeRepository.find(hikeId) ?: return null
        return hike.getSignUpStatus(signUpId)
    }

    override fun processSignUp(hikeId: UUID, hikerId: UUID): SignUp? {
        val hike = hikeRepository.find(hikeId) ?: return null
        val wasFull = hike.status == HikeStatus.FULL
        val signUp = hike.addSignUp(hikerId, signUpFactory)
        hike.updateStatusFull()
        val stateChanges = hike.inspectStateChanges(signUp, wasFull)
        hikeRepository.save(hike)
        stateChanges.forEach(eventEmitter::emit)
        return signUp
    }

    override fun cancelSignUp(hikeId: UUID, signUpId: UUID): UUID? {
        val hike = hikeRepository.find(hikeId) ?: return null
        val cancelledSignUp = hike.snapshotSignUps().find { it.id == signUpId } ?: return null
        if (cancelledSignUp.status == SignUpStatus.CANCELLED) return null
        val promotedId = hike.cancelSignUp(signUpId)
        hikeRepository.save(hike)
        eventEmitter.emit(
            CancelledSignUp(
                UUID.randomUUID(),
                LocalDateTime.now(),
                hikeId,
                signUpId,
                cancelledSignUp.hikerId
            )
        )
        if (promotedId != null) {
            val promotedSignUp = requireNotNull(hike.snapshotSignUps().find { it.id == promotedId }) {
                "Promoted sign-up $promotedId was not found on hike $hikeId"
            }
            check(promotedSignUp.status == SignUpStatus.CONFIRMED) {
                "Promoted sign-up $promotedId is not confirmed"
            }
            eventEmitter.emit(
                SignUpPromoted(
                    UUID.randomUUID(),
                    LocalDateTime.now(),
                    hikeId,
                    promotedSignUp.id,
                    promotedSignUp.hikerId
                )
            )
        }
        return promotedId
    }

    override fun closeHike(hikeId: UUID, actorId: UUID?): Boolean {
        val hike = hikeRepository.find(hikeId) ?: return false
        hike.closeHike()
        hikeRepository.save(hike)
        eventEmitter.emit(HikeClosed(UUID.randomUUID(), LocalDateTime.now(), hikeId, actorId))
        return true
    }
    
    override fun queryHike(hikeQuery: HikeQueryDto, skillLevel: SkillLevel?): List<Hike>? {
        if (hikeQuery.trailName.isNullOrBlank() && hikeQuery.date == null && hikeQuery.difficulty == null) {
            return hikeRepository.findByDateAsc(skillLevel)
        }
        return hikeRepository.findByQuery(hikeQuery, skillLevel)
    }
}
