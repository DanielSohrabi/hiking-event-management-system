package seg3102.carhms.domain.hikemanagement.valueobjects

import java.time.LocalDateTime
import java.util.UUID

data class Cancellation(
    val userId: UUID,
    val reason: String,
    val cancelledAt: LocalDateTime
)
