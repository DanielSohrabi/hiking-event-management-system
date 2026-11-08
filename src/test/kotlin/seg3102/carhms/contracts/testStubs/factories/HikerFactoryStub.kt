package seg3102.carhms.contracts.testStubs.factories

import seg3102.carhms.application.dtos.queries.CertificationInfoDto
import seg3102.carhms.application.dtos.queries.HikerCreateDto
import seg3102.carhms.domain.profilemanagement.entities.Hiker
import seg3102.carhms.domain.profilemanagement.entities.LeaderCertification
import seg3102.carhms.domain.profilemanagement.factories.HikerFactory
import seg3102.carhms.domain.profilemanagement.valueobjects.Address
import seg3102.carhms.domain.profilemanagement.valueobjects.EmergencyContact
import seg3102.carhms.domain.profilemanagement.valueobjects.LiabilityWaiver
import seg3102.carhms.application.dtos.queries.MembershipStatus
import java.time.LocalDate
import java.util.UUID

class HikerFactoryStub : HikerFactory {
    override fun createHiker(hikerInfo: HikerCreateDto, accountId: UUID): Hiker = Hiker(
            id = UUID.randomUUID(),
            userAccountId = accountId,
            firstName = hikerInfo.firstname,
            lastName = hikerInfo.lastname,
            email = hikerInfo.email,
            phoneNumber = hikerInfo.phoneNumber,
            dateOfBirth = hikerInfo.dateOfBirth,
            skillLevel = hikerInfo.skillLevel,
            membershipStatus = MembershipStatus.ACTIVE,
            homeAddress = Address(
                hikerInfo.homeAddress.street,
                hikerInfo.homeAddress.city,
                hikerInfo.homeAddress.province,
                hikerInfo.homeAddress.postalCode
            ),
            emergencyContact = EmergencyContact(
                hikerInfo.emergencyContactName,
                hikerInfo.emergencyContactPhone
            ),
            waiver = LiabilityWaiver(LocalDate.now()),
            legalGuardianName = hikerInfo.legalGuardianName
    )

    override fun createLeaderCertification(certificationInfo: CertificationInfoDto) =
        LeaderCertification(
            UUID.randomUUID(),
            certificationInfo.certificateNumber,
            certificationInfo.issueDate,
            certificationInfo.expiryDate,
            certificationInfo.organizerLevel
        )
}
