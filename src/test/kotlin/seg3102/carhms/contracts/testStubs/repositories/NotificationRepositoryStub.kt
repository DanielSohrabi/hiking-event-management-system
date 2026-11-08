package seg3102.carhms.contracts.testStubs.repositories

import seg3102.carhms.domain.notificationsystem.entities.Notification
import seg3102.carhms.domain.notificationsystem.repositories.NotificationRepository

class NotificationRepositoryStub : NotificationRepository {
    val notifications = mutableListOf<Notification>()

    override fun save(notification: Notification) {
        notifications.add(notification)
    }
}
