package seg3102.carhms.domain.notificationsystem.facade

import seg3102.carhms.domain.hikemanagement.entities.Hike
import seg3102.carhms.domain.trail.entities.Trail
import seg3102.carhms.domain.weathermanagement.entities.WeatherForecast
import java.util.UUID

interface NotificationFacade {
    fun waitListPromotion(hikerId: UUID, emailAddress: String, hikeId: UUID): Boolean
    fun sendHikeReminder(
        hikerId: UUID,
        email: String,
        hike: Hike,
        trail: Trail,
        forecast: WeatherForecast?
    ): Boolean
}
