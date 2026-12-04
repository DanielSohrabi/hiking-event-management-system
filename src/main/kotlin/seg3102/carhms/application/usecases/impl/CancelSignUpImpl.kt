package seg3102.carhms.application.usecases.impl

import seg3102.carhms.application.usecases.CancelSignUp
import seg3102.carhms.domain.hikemanagement.entities.HikeStatus
import seg3102.carhms.domain.hikemanagement.entities.SignUpStatus
import seg3102.carhms.domain.hikemanagement.facade.HikeFacade
import seg3102.carhms.domain.notificationsystem.facade.NotificationFacade
import seg3102.carhms.domain.profilemanagement.facade.ProfileFacade
import java.util.UUID

class CancelSignUpImpl(
    private val hikeFacade: HikeFacade,
    private val notificationFacade: NotificationFacade,
    private val profileFacade: ProfileFacade
) : CancelSignUp {

    override fun cancelSignUp(hikeId: UUID, signUpId: UUID): Boolean {
        val hikeStatus = hikeFacade.getHikeStatus(hikeId) ?: return false
        val signUpStatus = hikeFacade.getSignUpStatus(hikeId, signUpId) ?: return false

        if ((hikeStatus == HikeStatus.OPEN || hikeStatus == HikeStatus.FULL) &&
            (signUpStatus == SignUpStatus.CONFIRMED || signUpStatus == SignUpStatus.WAITLISTED)
        ) {
            val promotedSignUpId = hikeFacade.cancelSignUp(hikeId, signUpId)
            if (promotedSignUpId != null) {
                val promotedSignUp = hikeFacade.getHike(hikeId)
                    ?.snapshotSignUps()
                    ?.find { it.id == promotedSignUpId }
                    ?: throw IllegalStateException("Promoted sign-up is missing")
                val email = profileFacade.getHikerEmailAddress(promotedSignUp.hikerId)
                    ?: throw IllegalStateException("Promoted hiker does not have an email address")
                notificationFacade.waitListPromotion(promotedSignUp.hikerId, email, hikeId)
            }
            return true
        }

        return false
    }
}
