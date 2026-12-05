package seg3102.carhms.application.dtos.queries

data class SignUpHikeResultDto(
    val signUpId: String,
    val signUpStatus: String,
    val hikeStatus: String,
    val waitlistPosition: Int?,
)
