package seg3102.carhms.domain.hikemanagement.valueobjects

import java.time.Duration
import java.time.LocalDateTime

data class HikeSchedule(
    val startDate: LocalDateTime,
    val duration: Duration,
    val registrationDeadline: LocalDateTime
)
