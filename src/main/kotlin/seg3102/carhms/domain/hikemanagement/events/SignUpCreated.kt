package seg3102.carhms.domain.hikemanagement.events

import seg3102.carhms.domain.common.DomainEvent
import seg3102.carhms.domain.hikemanagement.entities.SignUpStatus
import java.time.LocalDateTime
import java.util.UUID

data class SignUpCreated(
    val id: UUID,
    val occurredOn: LocalDateTime,
    val hikeId: UUID,
    val signUpId: UUID,
    val hikerId: UUID,
    val status: SignUpStatus
) : DomainEvent
