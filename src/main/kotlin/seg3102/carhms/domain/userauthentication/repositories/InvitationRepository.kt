package seg3102.carhms.domain.userauthentication.repositories

import seg3102.carhms.domain.userauthentication.entities.Invitation
import java.util.UUID

interface InvitationRepository {
    fun getByCode(invitationCode: String): Invitation?
}