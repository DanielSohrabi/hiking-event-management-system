package seg3102.carhms.domain.notificationsystem.facade

import java.util.UUID

interface NotificationFacade {
    fun waitListPromotion(promotedSignUpId: UUID)
}
