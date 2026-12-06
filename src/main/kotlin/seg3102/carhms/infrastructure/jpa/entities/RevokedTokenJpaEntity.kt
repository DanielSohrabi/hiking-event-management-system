package seg3102.carhms.infrastructure.jpa.entities

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.LocalDateTime

@Entity
@Table(name = "revoked_tokens")
class RevokedTokenJpaEntity(
    @Id
    @Column(name = "token_fingerprint", length = 64)
    var tokenFingerprint: String = "",
    @Column(name = "expires_at", nullable = false)
    var expiresAt: LocalDateTime = LocalDateTime.MIN,
)
