package seg3102.carhms.domain.hikemanagement.valueobjects

import java.util.UUID

data class HikeSpecification(
    val creatorId: UUID,
    val trailId: UUID,
    val title: String,
    val description: String,
    val schedule: HikeSchedule,
    val capacity: Int,
    val difficulty: String,
    val meetingPoint: MeetingPoint
) {
    init {
        require(title.isNotBlank() && description.isNotBlank()) { "Title and description are required" }
        require(capacity > 0 && !schedule.duration.isNegative && !schedule.duration.isZero) { "Capacity and duration must be positive" }
        require(schedule.registrationDeadline >= schedule.startDate.minusWeeks(2) &&
            schedule.registrationDeadline < schedule.startDate) { "Invalid registration deadline" }
    }
}
