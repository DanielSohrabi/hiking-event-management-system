package seg3102.carhms.adapters.repositories

import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import seg3102.carhms.adapters.repositories.converters.UserJpaConverter
import seg3102.carhms.domain.userauthentication.entities.UserAccount
import seg3102.carhms.domain.userauthentication.repositories.UserAccountRepository
import seg3102.carhms.infrastructure.jpa.dao.UserJpaRepository
import java.util.UUID

@Component
class UserAccountJpaAdapter(
    private val userRepository: UserJpaRepository,
    private val userJpaConverter: UserJpaConverter
) : UserAccountRepository {

    @Transactional(readOnly = true)
    override fun findByEmail(email: String): UserAccount? =
        userRepository.findByEmailIgnoreCase(email.trim())?.let { userJpaConverter.toModel(it) }

    @Transactional(readOnly = true)
    override fun find(id: UUID): UserAccount? =
        userRepository.findById(id).map { userJpaConverter.toModel(it) }.orElse(null)

    @Transactional
    override fun add(userAccount: UserAccount) {
        userRepository.save(userJpaConverter.toJpa(userAccount))
    }
}
