package seg3102.carhms.infrastructure.web.api

import org.springframework.http.HttpStatus
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import seg3102.carhms.infrastructure.security.UserDetailsImpl
import seg3102.carhms.infrastructure.security.credentials.ERole
import java.util.UUID

/** The user authenticated (Bearer JWT) on the current API request. */
@Component
class CurrentUser {
    fun principal(): UserDetailsImpl =
        SecurityContextHolder.getContext().authentication?.principal as? UserDetailsImpl
            ?: throw ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Authentication required")

    fun id(): UUID = principal().id

    fun idOrNull(): UUID? {
        val authentication = SecurityContextHolder.getContext().authentication ?: return null
        if (!authentication.isAuthenticated) return null
        return (authentication.principal as? UserDetailsImpl)?.id
    }

    fun email(): String = principal().username

    fun role(): ERole = principal().role

    fun optionalId(): UUID? =
        (SecurityContextHolder.getContext().authentication?.principal as? UserDetailsImpl)?.id
}
