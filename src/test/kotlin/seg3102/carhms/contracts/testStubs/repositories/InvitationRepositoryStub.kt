package seg3102.carhms.contracts.testStubs.repositories

import seg3102.carhms.domain.userauthentication.entities.Invitation
import seg3102.carhms.domain.userauthentication.repositories.InvitationRepository
import java.util.UUID

class InvitationRepositoryStub: InvitationRepository {
    private val invitations = mutableMapOf<String, Invitation>()

    override fun findByCode(invitationCode: String): Invitation? = invitations[invitationCode]

    override fun update(invitation: Invitation) {
        invitations[invitation.invitationCode] = invitation
    }

    fun add(invitation: Invitation) {
        invitations[invitation.invitationCode] = invitation
    }
}