package seg3102.carhms.application.dtos.queries

import java.time.LocalDate

data class HikerInfoDto(
    val emailAddress: String,
    val firstName: String,
    val lastName: String,
    val phoneNum: String,
    val homeAddress: AddressCreateDto, 
    val dateOfBirth: LocalDate,
    val emergencyContactName: String,
    val emergencyContactNum: String,
    val skillLevel: SkillLevel
)

enum class SkillLevel {
    BEGINNER, INTERMEDIATE, ADVANCED, EXPERT
}
