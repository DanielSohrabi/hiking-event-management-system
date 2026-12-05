package seg3102.carhms.application.usecases.impl

import seg3102.carhms.application.services.TokenRevocationService
import seg3102.carhms.application.usecases.SignOut
import java.time.Instant

class SignOutImpl(
    private val tokenRevocationService: TokenRevocationService,
) : SignOut {
    override fun signOut(token: String, expiresAt: Instant) {
        tokenRevocationService.revoke(token, expiresAt)
    }
}
