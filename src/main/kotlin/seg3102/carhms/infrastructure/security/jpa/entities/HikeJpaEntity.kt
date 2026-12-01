package seg3102.carhms.infrastructure.jpa.entities

import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import seg3102.carhms.domain.hikemanagement.entities.HikeStatus
import seg3102.carhms.domain.hikemanagement.entities.SignUpStatus
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "hikes")
class HikeJpaEntity(
    @Id var id: UUID,
    @Column(name = "creator_id", nullable = false) var creatorId: UUID,
    @Column(name = "trail_id", nullable = false) var trailId: UUID,
    @Column(nullable = false) var title: String,
    @Column(nullable = false, columnDefinition = "TEXT") var description: String,
    @Column(nullable = false) var capacity: Int,
    @Column(nullable = false) var difficulty: String,
    @Column(name = "start_date", nullable = false) var startDate: LocalDateTime,
    @Column(name = "duration_seconds", nullable = false) var durationSeconds: Long,
    @Column(name = "registration_deadline", nullable = false) var registrationDeadline: LocalDateTime,
    @Column(name = "meeting_latitude", nullable = false) var meetingLatitude: Double,
    @Column(name = "meeting_longitude", nullable = false) var meetingLongitude: Double,
    @Enumerated(EnumType.STRING) @Column(nullable = false) var status: HikeStatus,
    @Column(name = "cancelled_by") var cancelledBy: UUID?,
    @Column(name = "cancellation_reason", columnDefinition = "TEXT") var cancellationReason: String?,
    @Column(name = "cancelled_at") var cancelledAt: LocalDateTime?,
    @OneToMany(cascade = [CascadeType.ALL], orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "hike_id", nullable = false)
    var signUps: MutableList<SignUpJpaEntity> = mutableListOf()
)

@Entity
@Table(name = "hike_signups")
class SignUpJpaEntity(
    @Id var id: UUID,
    @Column(name = "hiker_id", nullable = false) var hikerId: UUID,
    @Column(name = "joined_at", nullable = false) var joinedAt: LocalDateTime,
    @Enumerated(EnumType.STRING) @Column(nullable = false) var status: SignUpStatus
)
