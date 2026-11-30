package seg3102.carhms.infrastructure.jpa.entities

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import seg3102.carhms.domain.trail.entities.DifficultyLevel
import seg3102.carhms.domain.trail.valueobjects.Season
import java.util.UUID

@Entity
@Table(name = "trails")
class TrailJpaEntity(
    @Id var id: UUID,
    @Column(nullable = false) var name: String,
    @Column(nullable = false) var type: String,
    @Column(nullable = false) var surface: String,
    @Enumerated(EnumType.STRING) @Column(nullable = false) var difficulty: DifficultyLevel,
    @Column(name = "parking_avail", nullable = false) var parkingAvail: Boolean,
    @Column(name = "hiking_permitted", nullable = false) var hikingPermitted: Boolean,
    @Enumerated(EnumType.STRING) @Column(name = "open_season", nullable = false) var openSeason: Season,
    @Column(name = "open_start_month", nullable = false) var openStartMonth: String,
    @Column(name = "open_end_month", nullable = false) var openEndMonth: String,
    @Column(nullable = false) var sector: String,
    @Column(nullable = false) var area: String,
    @Column(name = "start_latitude", nullable = false) var startLatitude: Double,
    @Column(name = "start_longitude", nullable = false) var startLongitude: Double,
    @Column(nullable = false, columnDefinition = "TEXT") var path: String
)
