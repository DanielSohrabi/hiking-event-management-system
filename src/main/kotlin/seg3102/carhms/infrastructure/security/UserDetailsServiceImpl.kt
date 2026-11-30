package seg3102.carhms.infrastructure.security

import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service
import seg3102.carhms.infrastructure.security.credentials.UserCredentialsRepository

@Service
class UserDetailsServiceImpl(
    private val userRepository: UserCredentialsRepository,
) : UserDetailsService {

    override fun loadUserByUsername(username: String): UserDetails {
        val user = userRepository.findByEmail(username)
            ?: throw UsernameNotFoundException("User with email '$username' not found")
        return UserDetailsImpl.build(user)
    }
}
