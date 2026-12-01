package seg3102.carhms.adapters.factories

import org.springframework.stereotype.Component
import seg3102.carhms.domain.hikemanagement.entities.Hike
import seg3102.carhms.domain.notificationsystem.entities.Notification
import seg3102.carhms.domain.notificationsystem.entities.NotificationContent
import seg3102.carhms.domain.notificationsystem.entities.NotificationType
import seg3102.carhms.domain.notificationsystem.factories.NotificationFactory
import seg3102.carhms.domain.trail.entities.Trail
import seg3102.carhms.domain.weathermanagement.entities.WeatherForecast
import java.time.LocalDateTime
import java.util.UUID


@Component
class NotificationDtoFactory : NotificationFactory {
    override fun createHikeReminder(
        hikerId: UUID,
        emailAddress: String,
        hike: Hike,
        trail: Trail,
        forecast: WeatherForecast?
    ) = Notification(
        UUID.randomUUID(),
        hikerId,
        hike.id,
        LocalDateTime.now(),
        emailAddress,
        NotificationContent(
            "Hike reminder",
            "Date and start time: ${hike.schedule.startDate}\n" +
                "Trail: ${trail.name}\n" +
                "Starting point: ${hike.meetingPoint.latitude}, ${hike.meetingPoint.longitude}" +
                (forecast?.let { "\nWeather forecast: ${it.condition.conditionType}" } ?: "") +
                (if (forecast?.condition?.precipitationPredicted == true) "\nWarning: rain or snow is expected." else ""),
            forecast?.condition?.precipitationPredicted == true
        ),
        NotificationType("HIKE_REMINDER")
    )

    override fun createWaitListPromotion(promotedSignUpId: UUID) = Notification(
        UUID.randomUUID(),
        UUID.randomUUID(),
        UUID.randomUUID(),
        LocalDateTime.now(),
        "waitlisted@example.com",
        NotificationContent(
            "Waitlist Promotion",
            "A spot has opened up and your sign-up has been confirmed.",
            false
        ),
        NotificationType("WAITLIST_PROMOTION")
    )
}
