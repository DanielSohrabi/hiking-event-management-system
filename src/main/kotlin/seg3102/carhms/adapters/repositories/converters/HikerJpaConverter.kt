package seg3102.carhms.adapters.repositories.converters

import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.ReportingPolicy
import seg3102.carhms.domain.profilemanagement.entities.Hiker
import seg3102.carhms.domain.profilemanagement.entities.LeaderCertification
import seg3102.carhms.domain.profilemanagement.valueobjects.Address
import seg3102.carhms.domain.profilemanagement.valueobjects.EmergencyContact
import seg3102.carhms.domain.profilemanagement.valueobjects.LiabilityWaiver
import seg3102.carhms.infrastructure.jpa.entities.HikerJpaEntity

@Mapper(
    componentModel = "spring",
    imports = [Address::class, EmergencyContact::class, LeaderCertification::class, LiabilityWaiver::class],
    unmappedTargetPolicy = ReportingPolicy.ERROR
)
interface HikerJpaConverter {
    @Mapping(target = "street", source = "homeAddress.street")
    @Mapping(target = "city", source = "homeAddress.city")
    @Mapping(target = "province", source = "homeAddress.province")
    @Mapping(target = "postalCode", source = "homeAddress.postalCode")
    @Mapping(target = "emergencyContactName", source = "emergencyContact.name")
    @Mapping(target = "emergencyContactPhone", source = "emergencyContact.phoneNumber")
    @Mapping(target = "waiverAcceptedOn", source = "waiver.acceptedOn")
    @Mapping(target = "waiverGuardianName", source = "waiver.legalGaurdianName")
    @Mapping(target = "certId", source = "certification.id")
    @Mapping(target = "certNumber", source = "certification.certificateNumber")
    @Mapping(target = "certIssueDate", source = "certification.issueDate")
    @Mapping(target = "certExpiryDate", source = "certification.expiryDate")
    @Mapping(target = "certOrganizerLevel", source = "certification.organizerLevel")
    fun toJpa(hiker: Hiker): HikerJpaEntity

    @Mapping(
        target = "homeAddress",
        expression = "java(new Address(entity.getStreet(), entity.getCity(), entity.getProvince(), entity.getPostalCode()))"
    )
    @Mapping(
        target = "emergencyContact",
        expression = "java(new EmergencyContact(entity.getEmergencyContactName(), entity.getEmergencyContactPhone()))"
    )
    @Mapping(
        target = "waiver",
        expression = "java(new LiabilityWaiver(entity.getWaiverAcceptedOn(), entity.getWaiverGuardianName()))"
    )
    @Mapping(
        target = "certification",
        expression = "java(entity.getCertId() != null && entity.getCertNumber() != null && entity.getCertIssueDate() != null && entity.getCertExpiryDate() != null && entity.getCertOrganizerLevel() != null ? new LeaderCertification(entity.getCertId(), entity.getCertNumber(), entity.getCertIssueDate(), entity.getCertExpiryDate(), entity.getCertOrganizerLevel()) : null)"
    )
    @Mapping(target = "leaderCertification", ignore = true)
    @Mapping(target = "organizerLevelExplicit", ignore = true)
    fun toModel(entity: HikerJpaEntity): Hiker
}
