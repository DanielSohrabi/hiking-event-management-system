package seg3102.carhms.application.dtos.responses

import seg3102.carhms.application.dtos.queries.AddressCreateDto
import seg3102.carhms.application.dtos.queries.MembershipStatus
import seg3102.carhms.application.dtos.queries.OrganizerLevel
import seg3102.carhms.application.dtos.queries.SkillLevel
import java.time.LocalDate
import java.util.UUID

data class LeaderCertificationViewDto(
    val id: UUID,
    val certificateNumber: String,
    val issueDate: LocalDate,
    val expiryDate: LocalDate,
    val organizerLevel: OrganizerLevel,
)

data class HikerViewDto(
    val id: UUID,
    val userAccountId: UUID,
    val firstName: String,
    val lastName: String,
    val email: String,
    val phoneNumber: String,
    val dateOfBirth: LocalDate,
    val skillLevel: SkillLevel,
    val membershipStatus: MembershipStatus,
    val homeAddress: AddressCreateDto,
    val emergencyContactName: String,
    val emergencyContactPhone: String,
    val legalGuardianName: String?,
    val organizerLevel: OrganizerLevel?,
    val certification: LeaderCertificationViewDto?,
)
