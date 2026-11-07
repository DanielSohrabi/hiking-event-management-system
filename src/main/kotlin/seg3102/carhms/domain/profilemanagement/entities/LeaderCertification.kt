package seg3102.carhms.domain.profilemanagement.entities

import seg3102.carhms.application.dtos.queries.OrganizerLevel
import java.time.LocalDate
import java.util.UUID

class LeaderCertification(
    val id: UUID,
    val certificateNumber: String,
    val issueDate: LocalDate,
    val expiryDate: LocalDate,
    val organizerLevel: OrganizerLevel
)
