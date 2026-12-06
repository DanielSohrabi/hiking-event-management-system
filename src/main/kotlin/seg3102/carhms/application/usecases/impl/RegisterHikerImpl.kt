package seg3102.carhms.application.usecases.impl

import seg3102.carhms.application.dtos.queries.HikerCreateDto
import seg3102.carhms.application.usecases.RegisterHiker
import seg3102.carhms.domain.profilemanagement.facade.ProfileFacade
import seg3102.carhms.domain.userauthentication.facade.UserAccountFacade
import seg3102.carhms.domain.userauthentication.Role

import java.util.UUID

class RegisterHikerImpl(
    private val userAccountFacade: UserAccountFacade,
    private val profileFacade: ProfileFacade,
) : RegisterHiker {
    override fun registerHiker(hikerInfo: HikerCreateDto): UUID? {
        val invitation = userAccountFacade.getInvitationByCode(hikerInfo.invitationCode)
        val userAccount = userAccountFacade.getUserByEmail(hikerInfo.email)
        
        if (invitation != null && invitation.isActive && userAccount == null) {
            val userAccountId = userAccountFacade.registerAccount(hikerInfo.email, hikerInfo.password, Role.HIKER)
            val profileAccountId = profileFacade.registerHiker(hikerInfo, userAccountId)
            userAccountFacade.deactivateInvitation(invitation)

            return profileAccountId    
        }
        
        return null
    }
}