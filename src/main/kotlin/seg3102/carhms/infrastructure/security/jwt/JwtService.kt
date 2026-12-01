package seg3102.carhms.infrastructure.security.jwt

import io.jsonwebtoken.Claims
import io.jsonwebtoken.JwtException
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.io.Decoders
import io.jsonwebtoken.security.Keys
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Service
import seg3102.carhms.infrastructure.security.UserDetailsImpl
import java.time.Instant
import java.util.Date
import java.util.UUID
import javax.crypto.SecretKey

@Service
class JwtService(
    private val jwtProperties: JwtProperties,
) {
    private val signingKey: SecretKey by lazy {
        Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtProperties.secret))
    }

    fun generateToken(userDetails: UserDetailsImpl): String {
        val now = Instant.now()
        val issuedAt = Date.from(now)
        val expiration = Date.from(now.plusMillis(jwtProperties.expirationMs))

        return Jwts.builder()
            .subject(userDetails.username)
            .claim("role", userDetails.role.name)
            .claim("userId", userDetails.id.toString())
            .issuedAt(issuedAt)
            .expiration(expiration)
            .signWith(signingKey, Jwts.SIG.HS256)
            .compact()
    }

    fun extractEmail(token: String): String =
        extractAllClaims(token).subject

    fun extractRole(token: String): String? =
        extractAllClaims(token).get("role", String::class.java)

    fun extractUserId(token: String): UUID? =
        extractAllClaims(token).get("userId", String::class.java)?.let(UUID::fromString)

    fun extractExpiration(token: String): Instant =
        extractAllClaims(token).expiration.toInstant()

    fun isTokenValid(token: String, userDetails: UserDetails): Boolean =
        try {
            val claims = extractAllClaims(token)
            val email = claims.subject
            val expiration = claims.expiration.toInstant()
            email == userDetails.username && userDetails.isEnabled && expiration.isAfter(Instant.now())
        } catch (_: JwtException) {
            false
        } catch (_: IllegalArgumentException) {
            false
        }

    private fun extractAllClaims(token: String): Claims =
        Jwts.parser()
            .verifyWith(signingKey)
            .build()
            .parseSignedClaims(token)
            .payload
}
