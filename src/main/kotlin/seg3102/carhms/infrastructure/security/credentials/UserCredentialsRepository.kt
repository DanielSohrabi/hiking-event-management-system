package seg3102.carhms.infrastructure.security.credentials

interface UserCredentialsRepository {
    fun findByEmail(email: String): User?
    fun existsByEmail(email: String): Boolean
    fun save(user: User): User
}
