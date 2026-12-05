package seg3102.carhms.infrastructure.security.jwt

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import seg3102.carhms.application.services.TokenRevocationService
import seg3102.carhms.infrastructure.jpa.dao.RevokedTokenJpaRepository
import seg3102.carhms.infrastructure.jpa.entities.RevokedTokenJpaEntity
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset

@Service
class JpaTokenRevocationService(
    private val revokedTokens: RevokedTokenJpaRepository,
) : TokenRevocationService {

    @Transactional
    override fun revoke(token: String, expiresAt: Instant) {
        val now = LocalDateTime.now(ZoneOffset.UTC)
        revokedTokens.deleteAllByExpiresAtBefore(now)
        revokedTokens.save(
            RevokedTokenJpaEntity(
                tokenFingerprint = fingerprint(token),
                expiresAt = LocalDateTime.ofInstant(expiresAt, ZoneOffset.UTC),
            ),
        )
    }

    @Transactional(readOnly = true)
    override fun isRevoked(token: String): Boolean =
        revokedTokens.existsByTokenFingerprintAndExpiresAtAfter(
            fingerprint(token),
            LocalDateTime.now(ZoneOffset.UTC),
        )

    private fun fingerprint(token: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(token.toByteArray(StandardCharsets.UTF_8))
            .joinToString("") { byte -> "%02x".format(byte) }
}
