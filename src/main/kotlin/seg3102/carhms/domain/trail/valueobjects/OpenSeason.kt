package seg3102.carhms.domain.trail.valueobjects

data class OpenSeason(
    val season: Season,
    val startMonth: String,
    val endMonth: String
)

enum class Season {
    YEAR,
    SUMMER,
    WINTER
}