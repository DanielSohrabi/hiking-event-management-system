package seg3102.carhms.domain.userauthentication.entities

import java.util.UUID

class Invitation (
    val id: UUID,
    val invitationCode: String,
)