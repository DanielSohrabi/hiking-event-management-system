package seg3102.carhms.domain.profilemanagement.entities

import seg3102.carhms.application.dtos.queries.MembershipStatus
import seg3102.carhms.application.dtos.queries.SkillLevel
import seg3102.carhms.domain.profilemanagement.valueobjects.Address
import seg3102.carhms.domain.profilemanagement.valueobjects.EmergencyContact
import seg3102.carhms.domain.profilemanagement.valueobjects.LiabilityWaiver
import java.time.LocalDate
import seg3102.carhms.application.dtos.queries.HikerInfoDto
import seg3102.carhms.application.dtos.queries.OrganizerLevel
import seg3102.carhms.application.dtos.queries.StatusInfoDto
import java.util.UUID

class Hiker(
    val id: UUID,
    val userAccountId: UUID,
    var firstName: String,
    var lastName: String,
    var email: String,
    var phoneNumber: String,
    var dateOfBirth: LocalDate,
    var skillLevel: SkillLevel,
    var membershipStatus: MembershipStatus = MembershipStatus.ACTIVE,
    var homeAddress: Address,
    var emergencyContact: EmergencyContact,
    var waiver: LiabilityWaiver,
    var certification: LeaderCertification? = null
) {
    fun updateHikerInfo(hikerInfo: HikerInfoDto) {
        TODO("Not yet implemented")
    }

    fun setLeaderCertification(cert: LeaderCertification) {
        TODO("Not yet implemented")
    }

    fun setOrganizerLevel(organizerLevel: OrganizerLevel) {
        TODO("Not yet implemented")
    }

    fun updateMembershipStatus(statusInfo: StatusInfoDto) {
        TODO("Not yet implemented")
    }
}
