package seg3102.carhms.domain.hikemanagement.events

import seg3102.carhms.domain.common.DomainEvent
import java.time.LocalDateTime
import java.util.UUID

data class HikeBecameFull(
    val id: UUID,
    val occurredOn: LocalDateTime,
    val hikeId: UUID
) : DomainEvent
