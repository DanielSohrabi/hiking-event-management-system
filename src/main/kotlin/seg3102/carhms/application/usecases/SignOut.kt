package seg3102.carhms.application.usecases

import java.time.Instant

interface SignOut {
    fun signOut(token: String, expiresAt: Instant)
}
