package seg3102.carhms.domain.hikemanagement.valueobjects

data class MeetingPoint(
    val latitude: Double,
    val longitude: Double
) {
    init {
        require(latitude.isFinite() && latitude in -90.0..90.0) { "Meeting latitude must be between -90 and 90" }
        require(longitude.isFinite() && longitude in -180.0..180.0) { "Meeting longitude must be between -180 and 180" }
    }
}
