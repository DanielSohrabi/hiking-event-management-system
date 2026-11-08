package seg3102.carhms.domain.notificationsystem.repositories

import seg3102.carhms.domain.notificationsystem.entities.Notification

interface NotificationRepository {
    fun save(notification: Notification)
}
