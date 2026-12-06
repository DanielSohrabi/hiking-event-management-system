package seg3102.carhms.application.dtos.queries

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.UUID

data class HikeCreateDto(
    val title: String,
    val description: String,
    val trailId: UUID,
    val startDate: LocalDate,
    val startTime: LocalTime,
    val expectedDuration: Duration,
    val registrationDeadline: LocalDateTime,
    val capacity: Int,
    val meetingLatitude: Double? = null,
    val meetingLongitude: Double? = null,
)

