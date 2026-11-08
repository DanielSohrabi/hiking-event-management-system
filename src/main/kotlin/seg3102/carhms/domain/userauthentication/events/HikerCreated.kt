package seg3102.carhms.domain.userauthentication.events

import java.time.LocalDateTime
import java.util.UUID

class HikerCreated (
    val hikerId: UUID,
    val occuredAt: LocalDateTime,
)