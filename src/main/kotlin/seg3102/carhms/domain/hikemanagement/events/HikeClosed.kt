package seg3102.carhms.domain.hikemanagement.events

import seg3102.carhms.domain.common.DomainEvent
import java.time.LocalDateTime
import java.util.UUID

class HikeClosed(
    val id: UUID,
    val occurredOn: LocalDateTime,
    val hikeId: UUID,
    val actorId: UUID? = null
) : DomainEvent
