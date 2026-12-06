package seg3102.carhms.domain.userauthentication.facade

import seg3102.carhms.domain.userauthentication.Role
import seg3102.carhms.domain.userauthentication.entities.Invitation
import seg3102.carhms.domain.userauthentication.entities.UserAccount
import java.util.UUID

interface UserAccountFacade {
    fun getInvitationByCode(invitationCode: String): Invitation?
    fun deactivateInvitation(invitation: Invitation)
    fun getUserByEmail(email: String): UserAccount?
    fun getUserById(id: UUID): UserAccount?
    fun registerAccount(email: String, password: String, role: Role): UUID
}