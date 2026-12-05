package seg3102.carhms.domain.profilemanagement.facade

import seg3102.carhms.domain.profilemanagement.entities.Hiker
import seg3102.carhms.application.dtos.queries.MembershipStatus
import seg3102.carhms.application.dtos.queries.SkillLevel
import seg3102.carhms.application.dtos.queries.HikerInfoDto
import seg3102.carhms.application.dtos.queries.CertificationInfoDto
import seg3102.carhms.application.dtos.queries.HikerCreateDto
import seg3102.carhms.application.dtos.queries.StatusInfoDto
import java.util.UUID

interface ProfileFacade {
    fun getUser(hikerId: UUID): Hiker?
    fun getHikerByUserAccountId(accountId: UUID): Hiker?
    fun getUserByAccountId(userAccountId: UUID): Hiker?
    fun getAllHikers(): List<Hiker>
    fun updateHiker(hikerId: UUID, hikerInfo: HikerInfoDto): Boolean
    fun recordLeaderCertification(hikerId: UUID, certificationInfo: CertificationInfoDto)
    fun updateMembershipStatus(hikerId: UUID, statusInfo: StatusInfoDto)
    fun getHikerEmailAddress(hikerId: UUID): String?
    fun getMembershipStatus(hikerId: UUID): String?
    fun getHikerSkillLevel(hikerId: UUID): SkillLevel?
    fun validateHiker(hikerId: UUID): Pair<MembershipStatus, SkillLevel>?
    fun registerHiker(hikerInfo: HikerCreateDto, accountId: UUID): UUID?
}
