package seg3102.carhms.infrastructure.jpa.dao

import org.springframework.data.repository.CrudRepository
import seg3102.carhms.infrastructure.jpa.entities.UserJpaEntity
import java.util.UUID

interface UserJpaRepository : CrudRepository<UserJpaEntity, UUID> {
    fun findByEmailIgnoreCase(email: String): UserJpaEntity?
    fun existsByEmailIgnoreCase(email: String): Boolean
}
