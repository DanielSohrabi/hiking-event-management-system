package seg3102.carhms.domain.userauthentication.factories

import seg3102.carhms.domain.userauthentication.entities.Invitation
import java.util.UUID

interface InvitationFactory {
    fun createInvitation(invitationCode: String): Invitation
}