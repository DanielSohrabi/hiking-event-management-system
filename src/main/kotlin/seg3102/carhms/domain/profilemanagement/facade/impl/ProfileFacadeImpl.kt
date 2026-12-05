package seg3102.carhms.domain.profilemanagement.facade.impl

import seg3102.carhms.application.dtos.queries.CertificationInfoDto
import seg3102.carhms.application.dtos.queries.HikerCreateDto
import seg3102.carhms.application.dtos.queries.HikerInfoDto
import seg3102.carhms.application.dtos.queries.MembershipStatus
import seg3102.carhms.application.dtos.queries.SkillLevel
import seg3102.carhms.application.dtos.queries.StatusInfoDto
import seg3102.carhms.application.services.DomainEventEmitter
import seg3102.carhms.domain.profilemanagement.entities.Hiker
import seg3102.carhms.domain.profilemanagement.events.CertificationUpdated
import seg3102.carhms.domain.profilemanagement.events.HikerCreated
import seg3102.carhms.domain.profilemanagement.events.HikerInfoUpdated
import seg3102.carhms.domain.profilemanagement.events.StatusInfoUpdated
import seg3102.carhms.domain.profilemanagement.facade.ProfileFacade
import seg3102.carhms.domain.profilemanagement.factories.HikerFactory
import seg3102.carhms.domain.profilemanagement.repositories.HikerRepository
import java.time.LocalDateTime
import java.util.UUID

class ProfileFacadeImpl(
    private val hikerRepository: HikerRepository,
    private val hikerFactory: HikerFactory,
    private val eventEmitter: DomainEventEmitter
) : ProfileFacade {

    override fun getUser(hikerId: UUID): Hiker? {
        return hikerRepository.find(hikerId)
    }

    override fun getHikerByUserAccountId(accountId: UUID): Hiker? {
        return hikerRepository.findByUserAccountId(accountId)
    }

    override fun getUserByAccountId(userAccountId: UUID): Hiker? =
        hikerRepository.findByUserAccountId(userAccountId)

    override fun getAllHikers(): List<Hiker> =
        hikerRepository.findAll()

    override fun updateHiker(hikerId: UUID, hikerInfo: HikerInfoDto): Boolean {
        val hiker = hikerRepository.find(hikerId) ?: return false
        hiker.updateHikerInfo(hikerInfo)
        hikerRepository.save(hiker)
        eventEmitter.emit(HikerInfoUpdated(UUID.randomUUID(), LocalDateTime.now(), hikerId))
        return true
    }

    override fun recordLeaderCertification(hikerId: UUID, certificationInfo: CertificationInfoDto) {
        val hiker = hikerRepository.find(hikerId) ?: return
        val cert = hikerFactory.createLeaderCertification(certificationInfo)
        hiker.setLeaderCertification(cert)
        hiker.setOrganizerLevel(certificationInfo.organizerLevel)
        hikerRepository.save(hiker)
        eventEmitter.emit(CertificationUpdated(UUID.randomUUID(), LocalDateTime.now(), hikerId))
    }

    override fun updateMembershipStatus(hikerId: UUID, statusInfo: StatusInfoDto) {
        val hiker = hikerRepository.find(hikerId) ?: return
        hiker.updateMembershipStatus(statusInfo)
        hikerRepository.save(hiker)
        eventEmitter.emit(StatusInfoUpdated(UUID.randomUUID(), LocalDateTime.now(), hikerId))
    }

    override fun getHikerEmailAddress(hikerId: UUID): String? {
        return findHiker(hikerId)?.email
    }

    override fun getMembershipStatus(hikerId: UUID): String? {
        return hikerRepository.find(hikerId)?.membershipStatus?.name
    }

    override fun getHikerSkillLevel(hikerId: UUID): SkillLevel? {
        return findHiker(hikerId)?.skillLevel
    }

    override fun validateHiker(hikerId: UUID): Pair<MembershipStatus, SkillLevel>? {
        val hiker = hikerRepository.find(hikerId) ?: return null
        return hiker.membershipStatus to hiker.skillLevel
    }

    private fun findHiker(id: UUID): Hiker? =
        hikerRepository.find(id) ?: hikerRepository.findByUserAccountId(id)

    override fun registerHiker(hikerInfo: HikerCreateDto, accountId: UUID): UUID? {
        val hiker = hikerFactory.createHiker(hikerInfo, accountId)
        hikerRepository.add(hiker)
        val hikerId = hiker.getHikerId()
        eventEmitter.emit(HikerCreated(hikerId, LocalDateTime.now()))
        
        return hikerId
    }
}
