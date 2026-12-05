package seg3102.carhms.infrastructure.jpa.dao

import org.springframework.data.repository.CrudRepository
import seg3102.carhms.infrastructure.jpa.entities.RevokedTokenJpaEntity
import java.time.LocalDateTime

interface RevokedTokenJpaRepository : CrudRepository<RevokedTokenJpaEntity, String> {
    fun existsByTokenFingerprintAndExpiresAtAfter(tokenFingerprint: String, expiresAt: LocalDateTime): Boolean
    fun deleteAllByExpiresAtBefore(expiresAt: LocalDateTime)
}
