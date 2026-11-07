package seg3102.carhms.domain.profilemanagement.facade

import seg3102.carhms.domain.profilemanagement.entities.Hiker
import seg3102.carhms.application.dtos.queries.MembershipStatus
import seg3102.carhms.application.dtos.queries.SkillLevel
import seg3102.carhms.application.dtos.queries.HikerInfoDto
import java.util.UUID

interface ProfileFacade {
    fun getHiker(hikerId: UUID): Hiker?
    fun getHikerEmailAddress(hikerId: UUID): String?
    fun getMembershipStatus(hikerId: UUID): String?
    fun getHikerSkillLevel(hikerId: UUID): String?
    fun validateHiker(hikerId: UUID): Pair<MembershipStatus, SkillLevel>?
    fun registerHiker(hikerInfo: HikerInfoDto, accountId: UUID)
}
