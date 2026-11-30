package seg3102.carhms.infrastructure.security.credentials

import org.springframework.stereotype.Repository
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

@Repository
class InMemoryUserCredentialsRepository : UserCredentialsRepository {
    private val usersByEmail = ConcurrentHashMap<String, User>()
    private val idGenerator = AtomicLong(1L)

    override fun findByEmail(email: String): User? =
        usersByEmail[normalizeEmail(email)]

    override fun existsByEmail(email: String): Boolean =
        usersByEmail.containsKey(normalizeEmail(email))

    override fun save(user: User): User {
        val normalizedEmail = normalizeEmail(user.email)
        user.email = normalizedEmail
        if (user.id == 0L) {
            user.id = idGenerator.getAndIncrement()
        }
        usersByEmail[normalizedEmail] = user
        return user
    }

    private fun normalizeEmail(email: String): String =
        email.trim().lowercase()
}
