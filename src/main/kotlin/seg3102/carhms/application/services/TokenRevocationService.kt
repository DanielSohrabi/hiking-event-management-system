package seg3102.carhms.application.services

import java.time.Instant

interface TokenRevocationService {
    fun revoke(token: String, expiresAt: Instant)
    fun isRevoked(token: String): Boolean
}
