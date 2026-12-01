package seg3102.carhms.adapters.repositories

import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import seg3102.carhms.adapters.repositories.converters.NotificationJpaConverter
import seg3102.carhms.domain.notificationsystem.entities.Notification
import seg3102.carhms.domain.notificationsystem.repositories.NotificationRepository
import seg3102.carhms.infrastructure.jpa.dao.NotificationJpaRepository

@Component
class NotificationJpaAdapter(
    private val notificationRepository: NotificationJpaRepository,
    private val notificationJpaConverter: NotificationJpaConverter
) : NotificationRepository {

    @Transactional
    override fun save(notification: Notification) {
        notificationRepository.save(notificationJpaConverter.toJpa(notification))
    }
}
