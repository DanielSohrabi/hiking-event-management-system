package seg3102.carhms.infrastructure.security

import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import seg3102.carhms.infrastructure.security.credentials.ERole
import seg3102.carhms.infrastructure.security.credentials.User

class UserDetailsImpl(
    val id: Long,
    private val email: String,
    private val password: String,
    private val enabled: Boolean,
    val role: ERole,
    private val authorities: Collection<GrantedAuthority>,
) : UserDetails {

    override fun getUsername(): String = email

    override fun getPassword(): String = password

    override fun getAuthorities(): Collection<GrantedAuthority> = authorities

    override fun isEnabled(): Boolean = enabled

    override fun isAccountNonExpired(): Boolean = true

    override fun isAccountNonLocked(): Boolean = true

    override fun isCredentialsNonExpired(): Boolean = true

    companion object {
        fun build(user: User): UserDetailsImpl =
            UserDetailsImpl(
                id = user.id,
                email = user.email,
                password = user.password,
                enabled = user.enabled,
                role = user.role,
                authorities = listOf(SimpleGrantedAuthority(user.role.name)),
            )
    }
}
