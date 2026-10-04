package application.dtos.queries

import java.time.LocalDate

data class HikerCreateDto(
    val email: String,
    val invitationCode: String,
    val password: String,
    val firstname: String,
    val lastname: String,
    val phoneNumber: String,
    val homeAddress: String,
    val dateOfBirth: LocalDate,
    val emergencyContactName: String,
    val emergencyContactPhone: String,
    val skillLevel: SkillLevel,
    val membershipStatus: MembershipStatus = MembershipStatus.ACTIVE
)

enum class SkillLevel {
    BEGINNER,
    INTERMEDIATE,
    ADVANCED,
    EXPERT
}

enum class MembershipStatus {
    ACTIVE,
    EXPIRED,
    SUSPENDED
}