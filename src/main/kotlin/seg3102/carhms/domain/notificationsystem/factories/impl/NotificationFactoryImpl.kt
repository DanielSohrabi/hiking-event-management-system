package seg3102.carhms.domain.notificationsystem.factories.impl

import seg3102.carhms.domain.hikemanagement.entities.Hike
import seg3102.carhms.domain.notificationsystem.entities.Notification
import seg3102.carhms.domain.notificationsystem.entities.NotificationContent
import seg3102.carhms.domain.notificationsystem.entities.NotificationType
import seg3102.carhms.domain.notificationsystem.factories.NotificationFactory
import seg3102.carhms.domain.trail.entities.Trail
import seg3102.carhms.domain.weathermanagement.entities.WeatherForecast
import java.time.LocalDateTime
import java.util.UUID

class NotificationFactoryImpl : NotificationFactory {
    override fun createHikeReminder(
        hikerId: UUID,
        emailAddress: String?,
        hike: Hike,
        trail: Trail,
        forecast: WeatherForecast?
    ): Notification {
        val includesWeatherWarning = forecast?.condition?.precipitationPredicted == true
        val weather = forecast?.let {
            "\nWeather forecast: ${it.condition.conditionType}, " +
                "${it.temperature.value}${it.temperature.unit}." +
                if (includesWeatherWarning) "\nWarning: rain or snow is expected." else ""
        } ?: ""

        val body = "Date and start time: ${hike.schedule.startDate}\n" +
            "Trail: ${trail.name}\n" +
            "Starting point: ${hike.meetingPoint.latitude}, ${hike.meetingPoint.longitude}" +
            weather

        return Notification(
            id = UUID.randomUUID(),
            hikerId = hikerId,
            hikeId = hike.id,
            sentDate = LocalDateTime.now(),
            emailAddress = emailAddress,
            content = NotificationContent(
                subject = "Hike reminder",
                body = body,
                includesWeatherWarning = includesWeatherWarning
            ),
            type = NotificationType("HIKE_REMINDER")
        )
    }
}
