package seg3102.carhms.domain.userauthentication.entities

import seg3102.carhms.domain.userauthentication.Role
import seg3102.carhms.domain.userauthentication.valueobjects.Credentials
import java.util.UUID

class UserAccount (
    val id: UUID,
    val role: Role,
    val credentials: Credentials,
) {
    fun getId(): UUID {
        return id
    }
}