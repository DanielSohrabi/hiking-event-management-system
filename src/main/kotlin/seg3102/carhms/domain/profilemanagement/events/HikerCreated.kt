package seg3102.carhms.domain.profilemanagement.events

import seg3102.carhms.domain.common.DomainEvent
import java.time.LocalDateTime
import java.util.UUID

class HikerCreated (
    val hikerId: UUID,
    val occuredAt: LocalDateTime,
): DomainEvent