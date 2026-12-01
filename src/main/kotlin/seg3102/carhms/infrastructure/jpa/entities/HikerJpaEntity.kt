package seg3102.carhms.infrastructure.jpa.entities

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import seg3102.carhms.application.dtos.queries.MembershipStatus
import seg3102.carhms.application.dtos.queries.OrganizerLevel
import seg3102.carhms.application.dtos.queries.SkillLevel
import java.time.LocalDate
import java.util.UUID

@Entity
@Table(name = "hikers")
class HikerJpaEntity(
    @Id var id: UUID,
    @Column(name = "user_account_id", nullable = false, unique = true) var userAccountId: UUID,
    @Column(name = "first_name", nullable = false) var firstName: String,
    @Column(name = "last_name", nullable = false) var lastName: String,
    @Column(nullable = false) var email: String,
    @Column(name = "phone_number", nullable = false) var phoneNumber: String,
    @Column(name = "date_of_birth", nullable = false) var dateOfBirth: LocalDate,
    @Enumerated(EnumType.STRING) @Column(name = "skill_level", nullable = false) var skillLevel: SkillLevel,
    @Enumerated(EnumType.STRING) @Column(name = "membership_status", nullable = false) var membershipStatus: MembershipStatus,
    @Column(nullable = false) var street: String,
    @Column(nullable = false) var city: String,
    @Column(nullable = false) var province: String,
    @Column(name = "postal_code", nullable = false) var postalCode: String,
    @Column(name = "emergency_contact_name", nullable = false) var emergencyContactName: String,
    @Column(name = "emergency_contact_phone", nullable = false) var emergencyContactPhone: String,
    @Column(name = "waiver_accepted_on") var waiverAcceptedOn: LocalDate?,
    @Column(name = "waiver_guardian_name") var waiverGuardianName: String?,
    @Column(name = "legal_guardian_name") var legalGuardianName: String?,
    @Enumerated(EnumType.STRING) @Column(name = "organizer_level") var organizerLevel: OrganizerLevel?,
    @Column(name = "cert_id") var certId: UUID?,
    @Column(name = "cert_number") var certNumber: String?,
    @Column(name = "cert_issue_date") var certIssueDate: LocalDate?,
    @Column(name = "cert_expiry_date") var certExpiryDate: LocalDate?,
    @Enumerated(EnumType.STRING) @Column(name = "cert_organizer_level") var certOrganizerLevel: OrganizerLevel?
)
