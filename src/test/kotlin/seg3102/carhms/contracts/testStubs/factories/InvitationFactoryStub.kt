package seg3102.carhms.contracts.testStubs.factories

import seg3102.carhms.domain.userauthentication.entities.Invitation
import seg3102.carhms.domain.userauthentication.factories.InvitationFactory
import java.util.UUID

class InvitationFactoryStub: InvitationFactory {
    override fun createInvitation(invitationCode: String): Invitation = Invitation(UUID.randomUUID(), invitationCode)
    
}