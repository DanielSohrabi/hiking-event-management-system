package seg3102.carhms.adapters.factories

import org.springframework.stereotype.Component
import seg3102.carhms.domain.userauthentication.entities.Invitation
import seg3102.carhms.domain.userauthentication.factories.InvitationFactory
import java.util.UUID

@Component
class InvitationDtoFactory : InvitationFactory {
    override fun createInvitation(invitationCode: String): Invitation = Invitation(UUID.randomUUID(), invitationCode)
}
