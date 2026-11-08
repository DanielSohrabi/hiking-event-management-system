package seg3102.carhms.domain.hikemanagement.events

import seg3102.carhms.domain.common.DomainEvent
import java.time.LocalDateTime
import java.util.UUID

data class HikeEvent(
    val hikeId: UUID,
    val type: String,
    val occurredAt: LocalDateTime,
    val actorId: UUID?,
    val signUpId: UUID? = null,
    val hikerId: UUID? = null
) : DomainEvent
