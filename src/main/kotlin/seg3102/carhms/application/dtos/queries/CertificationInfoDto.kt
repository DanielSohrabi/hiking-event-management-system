package seg3102.carhms.application.dtos.queries

import java.time.LocalDate

data class CertificationInfoDto(
    val certificateNumber: String,
    val issueDate: LocalDate,
    val expiryDate: LocalDate,
    val organizerLevel: OrganizerLevel
)

enum class OrganizerLevel {
    EASY, MODERATE, DIFFICULT, EXPERT
}