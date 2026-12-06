package seg3102.carhms.domain.userauthentication.facade.impl

import seg3102.carhms.domain.userauthentication.factories.UserAccountFactory
import seg3102.carhms.domain.userauthentication.repositories.UserAccountRepository
import seg3102.carhms.domain.userauthentication.entities.UserAccount
import seg3102.carhms.domain.userauthentication.entities.Invitation
import seg3102.carhms.domain.userauthentication.Role
import seg3102.carhms.domain.userauthentication.facade.UserAccountFacade
import seg3102.carhms.domain.userauthentication.repositories.InvitationRepository

import java.util.UUID

class UserAccountFacadeImpl(
    private val userAccountFactory: UserAccountFactory,
    private val userAccountRepository: UserAccountRepository,
    private val invitationRepository: InvitationRepository
) : UserAccountFacade {
    override fun getInvitationByCode(invitationCode: String): Invitation? {
        return invitationRepository.findByCode(invitationCode)
    }
    
    override fun deactivateInvitation(invitation: Invitation) {
        invitation.deactivate()
        invitationRepository.update(invitation)
    }

    override fun getUserByEmail(email: String): UserAccount? {
        return userAccountRepository.findByEmail(email)
    }
    
    override fun getUserById(id: UUID): UserAccount? {
        return userAccountRepository.find(id)
    }
    
    override fun registerAccount(email: String, password: String, role: Role): UUID {
        val userAccount = userAccountFactory.createUserAccount(email, password, role)
        userAccountRepository.add(userAccount)
        val userAccountId = userAccount.getId()
        
        return userAccountId
    }
}