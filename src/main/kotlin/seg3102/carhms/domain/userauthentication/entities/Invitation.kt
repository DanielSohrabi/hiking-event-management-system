package seg3102.carhms.domain.userauthentication.entities

import java.util.UUID

class Invitation(
    val id: UUID,
    val invitationCode: String,
    isActive: Boolean = true,
) {
    var isActive: Boolean = isActive
        private set

    fun deactivate() {
        isActive = false
    }
}
