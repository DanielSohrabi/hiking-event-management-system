package seg3102.carhms.infrastructure.security

import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import seg3102.carhms.infrastructure.jpa.dao.UserJpaRepository

@Service
class UserDetailsServiceImpl(
    private val userRepository: UserJpaRepository,
) : UserDetailsService {

    @Transactional(readOnly = true)
    override fun loadUserByUsername(username: String): UserDetails {
        val email = username.trim()
        val user = userRepository.findByEmailIgnoreCase(email)
            ?: throw UsernameNotFoundException("User with email '$email' not found")
        return UserDetailsImpl.build(user)
    }
}
