package seg3102.carhms.domain.profilemanagement.events

import seg3102.carhms.domain.common.DomainEvent
import java.time.LocalDateTime
import java.util.UUID

class StatusInfoUpdated(
    val id: UUID,
    val occurredOn: LocalDateTime,
    val hikerId: UUID
) : DomainEvent
