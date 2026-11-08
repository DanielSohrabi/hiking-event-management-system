package seg3102.carhms.domain.userauthentication.entities

import seg3102.carhms.domain.userauthentication.Role
import seg3102.carhms.domain.userauthentication.valueobjects.Credentials
import java.util.UUID
import kotlin.jvm.JvmName

class UserAccount (
    val id: UUID,
    val role: Role,
    val credentials: Credentials,
) {
    @JvmName("getIdExplicit")
    fun getId(): UUID {
        return id
    }
}