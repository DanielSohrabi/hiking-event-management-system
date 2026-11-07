package seg3102.carhms.domain.hikemanagement.entities

import java.time.LocalDateTime
import java.util.UUID

class SignUp(
    val id: UUID,
    val hikerId: UUID,
    val joinedAt: LocalDateTime,
    var status: SignUpStatus
)

enum class SignUpStatus { CONFIRMED, WAITLISTED, CANCELLED }
