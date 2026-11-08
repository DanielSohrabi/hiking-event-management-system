package seg3102.carhms.application.usecases.impl

import seg3102.carhms.application.usecases.CancelSignUp
import seg3102.carhms.domain.hikemanagement.entities.HikeStatus
import seg3102.carhms.domain.hikemanagement.entities.SignUpStatus
import seg3102.carhms.domain.hikemanagement.facade.HikeFacade
import seg3102.carhms.domain.notificationsystem.facade.NotificationFacade
import java.util.UUID

class CancelSignUpImpl(
    private val hikeFacade: HikeFacade,
    private val notificationFacade: NotificationFacade
) : CancelSignUp {

    override fun cancelSignUp(hikeId: UUID, signUpId: UUID): Boolean {
        val hikeStatus = hikeFacade.getHikeStatus(hikeId) ?: return false
        val signUpStatus = hikeFacade.getSignUpStatus(hikeId, signUpId) ?: return false

        if ((hikeStatus == HikeStatus.OPEN || hikeStatus == HikeStatus.FULL) &&
            (signUpStatus == SignUpStatus.CONFIRMED || signUpStatus == SignUpStatus.WAITLISTED)
        ) {
            val promotedSignUpId = hikeFacade.cancelSignUp(hikeId, signUpId)
            if (promotedSignUpId != null) {
                notificationFacade.waitListPromotion(promotedSignUpId)
            }
            return true
        }

        return false
    }
}
