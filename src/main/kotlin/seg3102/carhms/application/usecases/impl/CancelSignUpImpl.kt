package seg3102.carhms.application.usecases.impl

import seg3102.carhms.application.usecases.CancelSignUp
import seg3102.carhms.domain.hikemanagement.entities.HikeStatus
import seg3102.carhms.domain.hikemanagement.entities.SignUpStatus
import seg3102.carhms.domain.hikemanagement.facade.HikeFacade
import java.time.Clock
import java.time.LocalDateTime
import java.util.UUID

class CancelSignUpImpl(
    private val hikeFacade: HikeFacade,
    private val clock: Clock = Clock.systemDefaultZone(),
) : CancelSignUp {

    override fun cancelSignUp(hikeId: UUID, signUpId: UUID): Boolean {
        val hike = hikeFacade.getHike(hikeId) ?: return false
        val signUpStatus = hikeFacade.getSignUpStatus(hikeId, signUpId) ?: return false

        if ((hike.status == HikeStatus.OPEN || hike.status == HikeStatus.FULL) &&
            (signUpStatus == SignUpStatus.CONFIRMED || signUpStatus == SignUpStatus.WAITLISTED) &&
            LocalDateTime.now(clock).isBefore(hike.schedule.registrationDeadline)
        ) {
            hikeFacade.cancelSignUp(hikeId, signUpId)
            return true
        }

        return false
    }
}
