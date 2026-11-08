package seg3102.carhms.contracts.testStubs.repositories

import seg3102.carhms.domain.profilemanagement.entities.Hiker
import seg3102.carhms.domain.profilemanagement.repositories.HikerRepository
import seg3102.carhms.application.dtos.queries.MembershipStatus
import seg3102.carhms.application.dtos.queries.SkillLevel
import seg3102.carhms.domain.profilemanagement.valueobjects.Address
import seg3102.carhms.domain.profilemanagement.valueobjects.EmergencyContact
import seg3102.carhms.domain.profilemanagement.valueobjects.LiabilityWaiver
import java.time.LocalDate
import java.util.UUID

class HikerRepositoryStub : HikerRepository {
    private val hikers = mutableMapOf<UUID, Hiker>()

    override fun find(hikerId: UUID): Hiker? = hikers[hikerId]
    override fun save(hiker: Hiker) {
        hikers[hiker.id] = hiker
    }
    override fun add(hiker: Hiker) {
        hikers[hiker.id] = hiker
    }

    fun addEmail(hikerId: UUID, email: String) {
        save(
            Hiker(
                id = hikerId,
                userAccountId = UUID.randomUUID(),
                firstName = "Contract",
                lastName = "Hiker",
                email = email,
                phoneNumber = "613-555-0100",
                dateOfBirth = LocalDate.of(1990, 1, 1),
                skillLevel = SkillLevel.EXPERT,
                membershipStatus = MembershipStatus.ACTIVE,
                homeAddress = Address("1 Main Street", "Ottawa", "ON", "K1A 0A1"),
                emergencyContact = EmergencyContact("Emergency Contact", "613-555-0101"),
                waiver = LiabilityWaiver(LocalDate.now()),
                legalGuardianName = null
            )
        )
    }
}
