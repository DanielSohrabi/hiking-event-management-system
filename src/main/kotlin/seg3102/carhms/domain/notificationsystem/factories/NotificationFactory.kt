package seg3102.carhms.domain.notificationsystem.factories

import seg3102.carhms.domain.hikemanagement.entities.Hike
import seg3102.carhms.domain.notificationsystem.entities.Notification
import seg3102.carhms.domain.trail.entities.Trail
import seg3102.carhms.domain.weathermanagement.entities.WeatherForecast
import java.util.UUID

interface NotificationFactory {
    fun createHikeReminder(
        hikerId: UUID,
        emailAddress: String,
        hike: Hike,
        trail: Trail,
        forecast: WeatherForecast?
    ): Notification
    fun createWaitListPromotion(hikerId: UUID, emailAddress: String, hikeId: UUID): Notification
}