package seg3102.carhms.domain.profilemanagement.entities

import seg3102.carhms.application.dtos.queries.MembershipStatus
import seg3102.carhms.application.dtos.queries.SkillLevel
import seg3102.carhms.domain.profilemanagement.valueobjects.Address
import seg3102.carhms.domain.profilemanagement.valueobjects.EmergencyContact
import seg3102.carhms.domain.profilemanagement.valueobjects.LiabilityWaiver
import java.time.LocalDate
import kotlin.jvm.JvmName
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
    var certification: LeaderCertification? = null,
    var organizerLevel: OrganizerLevel? = null,
    val legalGuardianName: String? = null
) {

    fun updateHikerInfo(hikerInfo: HikerInfoDto) {
        this.firstName = hikerInfo.firstName
        this.lastName = hikerInfo.lastName
        this.email = hikerInfo.emailAddress
        this.phoneNumber = hikerInfo.phoneNum
        this.dateOfBirth = hikerInfo.dateOfBirth
        this.skillLevel = hikerInfo.skillLevel
        this.homeAddress = Address(
            street = hikerInfo.homeAddress.street,
            city = hikerInfo.homeAddress.city,
            province = hikerInfo.homeAddress.province,
            postalCode = hikerInfo.homeAddress.postalCode
        )
        this.emergencyContact = EmergencyContact(
            name = hikerInfo.emergencyContactName,
            phoneNumber = hikerInfo.emergencyContactNum
        )
    }

    fun setLeaderCertification(cert: LeaderCertification) {
        this.certification = cert
    }

    @JvmName("setOrganizerLevelExplicit")
    fun setOrganizerLevel(organizerLevel: OrganizerLevel) {
        this.organizerLevel = organizerLevel
    }

    fun updateMembershipStatus(statusInfo: StatusInfoDto) {
        this.membershipStatus = statusInfo.status
    }
    
    fun getHikerId(): UUID {
        return id
    }
}
