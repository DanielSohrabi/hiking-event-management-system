package seg3102.carhms.domain.trail.entities

import seg3102.carhms.domain.trail.valueobjects.OpenSeason
import seg3102.carhms.domain.trail.valueobjects.TrailLocation
import seg3102.carhms.domain.trail.valueobjects.TrailRoute
import java.util.UUID

class Trail(
    val id: UUID,
    var name: String,
    var type: String,
    var surface: String,
    var difficulty: DifficultyLevel,
    var parkingAvail: Boolean,
    var hikingPermitted: Boolean,
    var openSeason: OpenSeason,
    var trailLocation: TrailLocation,
    var trailRoute: TrailRoute
)

enum class DifficultyLevel {
    EASY,
    MODERATE,
    DIFFICULT,
    MOST_DIFFICULT
}
