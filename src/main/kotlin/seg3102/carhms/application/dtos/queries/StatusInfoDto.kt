package seg3102.carhms.application.dtos.queries

data class StatusInfoDto(
    val status: MembershipStatus
)

enum class MembershipStatus {
    ACTIVE, EXPIRED, SUSPENDED
}
