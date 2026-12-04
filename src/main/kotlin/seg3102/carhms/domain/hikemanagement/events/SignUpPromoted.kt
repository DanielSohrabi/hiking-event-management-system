package seg3102.carhms.domain.hikemanagement.events

import seg3102.carhms.domain.common.DomainEvent
import java.time.LocalDateTime
import java.util.UUID

data class SignUpPromoted(
    val id: UUID,
    val occurredOn: LocalDateTime,
    val hikeId: UUID,
    val signUpId: UUID,
    val hikerId: UUID
) : DomainEvent
