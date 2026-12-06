package seg3102.carhms.domain.userauthentication.repositories

import seg3102.carhms.domain.userauthentication.entities.Invitation
import java.util.UUID

interface InvitationRepository {
    fun findByCode(invitationCode: String): Invitation?
    fun update(invitation: Invitation)
}