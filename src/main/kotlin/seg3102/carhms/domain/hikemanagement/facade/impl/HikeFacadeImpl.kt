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
import seg3102.carhms.domain.hikemanagement.facade.HikeFacade
import seg3102.carhms.domain.hikemanagement.repositories.HikeRepository
import java.time.LocalDateTime
import java.util.UUID

class HikeFacadeImpl(
    private val hikeRepository: HikeRepository,
    private val eventEmitter: DomainEventEmitter) : HikeFacade {

    override fun getHike(hikeId: UUID): Hike? = hikeRepository.find(hikeId)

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
        val signUp = hike.addSignUp(hikerId)
        hike.updateStatusFull()
        val stateChanges = hike.inspectStateChanges(signUp, wasFull)
        hikeRepository.save(hike)
        stateChanges.forEach(eventEmitter::emit)
        return signUp
    }

    override fun cancelSignUp(hikeId: UUID, signUpId: UUID): UUID? {
        val hike = hikeRepository.find(hikeId) ?: return null
        val promotedId = hike.cancelSignUp(signUpId)
        hikeRepository.save(hike)
        eventEmitter.emit(CancelledSignUp(UUID.randomUUID(), LocalDateTime.now(), signUpId))
        return promotedId
    }

    override fun closeHike(hikeId: UUID): Boolean {
        val hike = hikeRepository.find(hikeId) ?: return false
        hike.closeHike()
        hikeRepository.save(hike)
        eventEmitter.emit(HikeClosed(UUID.randomUUID(), LocalDateTime.now(), hikeId))
        return true
    }
    
    override fun queryHike(hikeQuery: HikeQueryDto, skillLevel: SkillLevel?): List<Hike>? {
        if (hikeQuery.trailName == null && hikeQuery.date == null && hikeQuery.difficulty == null) {
            return hikeRepository.findByQuery(hikeQuery, skillLevel)
        }
        return hikeRepository.findByDateAsc(skillLevel)
    }
}
