package seg3102.carhms.infrastructure.security.credentials

import seg3102.carhms.domain.userauthentication.Role

enum class ERole {
    ROLE_HIKER,
    ROLE_ADMIN;

    companion object {
        fun fromDomainRole(role: Role): ERole = when (role) {
            Role.HIKER -> ROLE_HIKER
            Role.ADMINISTRATOR -> ROLE_ADMIN
        }
    }
}
