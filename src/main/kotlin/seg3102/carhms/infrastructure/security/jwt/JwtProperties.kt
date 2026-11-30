package seg3102.carhms.infrastructure.security.jwt

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

@Component
class JwtProperties(
    @Value("\${app.jwt.secret}")
    val secret: String,
    @Value("\${app.jwt.expiration-ms:86400000}")
    val expirationMs: Long,
)
