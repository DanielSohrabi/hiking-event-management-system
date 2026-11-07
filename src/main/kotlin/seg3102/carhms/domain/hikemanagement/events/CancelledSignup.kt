package seg3102.carhms.domain.hikemanagement.events

import java.time.LocalDateTime
import java.util.UUID

class CancelledSignup(
    val id: UUID,
    val occurredOn: LocalDateTime,
    val signUpId: UUID
)

