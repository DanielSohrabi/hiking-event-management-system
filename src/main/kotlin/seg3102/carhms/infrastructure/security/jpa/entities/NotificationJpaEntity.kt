package seg3102.carhms.infrastructure.jpa.entities

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "notifications")
class NotificationJpaEntity(
    @Id var id: UUID,
    @Column(name = "hiker_id", nullable = false) var hikerId: UUID,
    @Column(name = "hike_id", nullable = false) var hikeId: UUID,
    @Column(name = "sent_date", nullable = false) var sentDate: LocalDateTime,
    @Column(name = "email_address", nullable = false) var emailAddress: String,
    @Column(nullable = false) var subject: String,
    @Column(nullable = false, columnDefinition = "TEXT") var body: String,
    @Column(name = "includes_weather_warning", nullable = false) var includesWeatherWarning: Boolean,
    @Column(nullable = false) var type: String
)
