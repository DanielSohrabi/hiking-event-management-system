package seg3102.carhms.application.dtos.queries

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.UUID

data class HikeInfoDto(
    val id: UUID,
    val title: String,
    val description: String,
    val trailName: String,
    val startDate: LocalDate,
    val startTime: LocalTime,
    val expectedDuration: Duration,
    val registrationDeadline: LocalDateTime,
    val capacity: Int
)
// need to add info regarding difficluty, group leader, trail