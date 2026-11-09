package seg3102.carhms.application.usecases.impl

import seg3102.carhms.application.dtos.queries.CertificationInfoDto
import seg3102.carhms.application.dtos.queries.HikerInfoDto
import seg3102.carhms.application.dtos.queries.StatusInfoDto
import seg3102.carhms.application.usecases.UpdateHiker
import seg3102.carhms.domain.profilemanagement.facade.ProfileFacade
import seg3102.carhms.domain.userauthentication.facade.UserAccountFacade
import java.util.UUID

class UpdateHikerImpl(
    private val profileFacade: ProfileFacade,
    private val userAccountFacade: UserAccountFacade
) : UpdateHiker {

    override fun updateHiker(hikerId: UUID, hikerInfo: HikerInfoDto): Boolean {
        val hiker = profileFacade.getUser(hikerId) ?: return false
        return profileFacade.updateHiker(hikerId, hikerInfo)
    }

    override fun updateMembershipStatus(adminId: UUID, hikerId: UUID, statusInfo: StatusInfoDto): Boolean {
        val hiker = profileFacade.getUser(hikerId) ?: return false
        val admin = userAccountFacade.getUserById(adminId) ?: return false
        profileFacade.updateMembershipStatus(hikerId, statusInfo)
        return true
    }

    override fun recordLeaderCertification(adminId: UUID, hikerId: UUID, certificationInfo: CertificationInfoDto): Boolean {
        val hiker = profileFacade.getUser(hikerId) ?: return false
        val admin = userAccountFacade.getUserById(adminId) ?: return false
        profileFacade.recordLeaderCertification(hikerId, certificationInfo)
        return true
    }
}
