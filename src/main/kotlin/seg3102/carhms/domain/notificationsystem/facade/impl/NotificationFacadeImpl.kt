package seg3102.carhms.domain.notificationsystem.facade.impl

import seg3102.carhms.application.services.EmailService
import seg3102.carhms.domain.hikemanagement.entities.Hike
import seg3102.carhms.domain.notificationsystem.entities.Notification
import seg3102.carhms.domain.notificationsystem.facade.NotificationFacade
import seg3102.carhms.domain.notificationsystem.factories.NotificationFactory
import seg3102.carhms.domain.notificationsystem.repositories.NotificationRepository
import seg3102.carhms.domain.trail.entities.Trail
import seg3102.carhms.domain.weathermanagement.entities.WeatherForecast
import java.util.UUID

class NotificationFacadeImpl(
    private val notificationFactory: NotificationFactory,
    private val emailService: EmailService,
    private val notificationRepository: NotificationRepository
) : NotificationFacade {

    override fun waitListPromotion(hikerId: UUID, emailAddress: String, hikeId: UUID): Boolean {
        val notification: Notification = notificationFactory.createWaitListPromotion(hikerId, emailAddress, hikeId)
        emailService.sendEmail(notification.emailAddress, "${notification.content.subject}\n${notification.content.body}")
        notificationRepository.save(notification)
        return true
    }

    override fun sendHikeReminder(
        hikerId: UUID,
        email: String,
        hike: Hike,
        trail: Trail,
        forecast: WeatherForecast?
    ): Boolean {
        val notification: Notification =
            notificationFactory.createHikeReminder(hikerId, email, hike, trail, forecast)
        emailService.sendEmail(
            email,
            "${notification.content.subject}\n${notification.content.body}"
        )
        notificationRepository.save(notification)
        return true
    }
}
