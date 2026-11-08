package seg3102.carhms.domain.hikemanagement.facade.impl

import seg3102.carhms.application.services.DomainEventEmitter
import seg3102.carhms.domain.hikemanagement.entities.Hike
import seg3102.carhms.domain.hikemanagement.entities.HikeStatus
import seg3102.carhms.domain.hikemanagement.entities.SignUpStatus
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

    override fun getHikeStatus(hikeId: UUID): HikeStatus? {
        val hike = hikeRepository.find(hikeId) ?: return null
        return hike.status
    }

    override fun getSignUpStatus(hikeId: UUID, signUpId: UUID): SignUpStatus? {
        val hike = hikeRepository.find(hikeId) ?: return null
        return hike.getSignUpStatus(signUpId)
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
}
