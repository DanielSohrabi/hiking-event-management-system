package seg3102.carhms.domain.notificationsystem.entities

import java.time.LocalDateTime
import java.util.UUID

data class Notification(
    val id: UUID,
    val hikerId: UUID,
    val hikeId: UUID,
    val sentDate: LocalDateTime,
    val emailAddress: String?,
    val content: NotificationContent,
    val type: NotificationType
)

data class NotificationContent(
    val subject: String,
    val body: String,
    val includesWeatherWarning: Boolean
)

data class NotificationType(
    val type: String
)
