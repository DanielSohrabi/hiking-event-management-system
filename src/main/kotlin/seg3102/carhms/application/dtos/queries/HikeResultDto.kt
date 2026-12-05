package seg3102.carhms.application.dtos.queries

import java.time.LocalDateTime
import java.util.UUID

data class HikeResultDto(
    val id: UUID,
    val title: String,
    val description: String,
    val trailName: String,
    val difficulty: String,
    val meetingPointName: String,
    val startDateTime: LocalDateTime,
    val durationMinutes: Long,
    val registrationDeadline: LocalDateTime,
    val organizerName: String,
    val status: String,
    val capacity: Int,
    val remainingSpots: Int,
    val isOrganizer: Boolean,
    val isParticipating: Boolean,
)
