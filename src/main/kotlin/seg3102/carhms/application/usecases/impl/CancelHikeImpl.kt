package seg3102.carhms.application.usecases.impl

import seg3102.carhms.application.services.*
import seg3102.carhms.application.usecases.CancelHike
import seg3102.carhms.domain.hikemanagement.facade.HikeFacade
import java.time.Clock
import java.time.LocalDateTime
import java.util.UUID

class CancelHikeImpl(private val hikes: HikeFacade, private val access: HikeAccessService,
                     private val email: HikeEmailService, private val retries: FailedHikeNotificationStore,
                     private val clock: Clock) : CancelHike {
    override fun cancelHike(userId: UUID, hikeId: UUID, reason: String): Boolean {
        access.requireSignedIn(userId)
        val affected = hikes.cancel(hikeId, userId, access.isAdministrator(userId), reason, LocalDateTime.now(clock))
        affected.forEach { hikerId ->
            val notice = CancellationNotice(hikeId, hikerId, reason)
            if (!email.sendCancellation(hikeId, hikerId, reason)) {
                retries.retainForRetry(notice)
            }
        }
        return true
    }
}
