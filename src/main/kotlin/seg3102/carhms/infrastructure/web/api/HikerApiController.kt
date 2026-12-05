package seg3102.carhms.infrastructure.web.api

import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import seg3102.carhms.application.dtos.queries.AddressCreateDto
import seg3102.carhms.application.dtos.queries.CertificationInfoDto
import seg3102.carhms.application.dtos.queries.HikerInfoDto
import seg3102.carhms.application.dtos.queries.MembershipStatus
import seg3102.carhms.application.dtos.queries.OrganizerLevel
import seg3102.carhms.application.dtos.queries.SkillLevel
import seg3102.carhms.application.dtos.queries.StatusInfoDto
import seg3102.carhms.application.usecases.UpdateHiker
import java.time.LocalDate
import java.util.UUID

data class UpdateHikerRequest(
    val emailAddress: String,
    val firstName: String,
    val lastName: String,
    val phoneNum: String,
    val homeAddress: AddressRequest,
    val dateOfBirth: String,
    val emergencyContactName: String,
    val emergencyContactNum: String,
    val skillLevel: SkillLevel,
)

data class UpdateMembershipStatusRequest(
    val status: MembershipStatus,
)

data class RecordLeaderCertificationRequest(
    val certificateNumber: String,
    val issueDate: String,
    val expiryDate: String,
    val organizerLevel: OrganizerLevel,
)

@RestController
@RequestMapping("/api/hikers")
class HikerApiController(
    private val updateHiker: UpdateHiker,
    private val currentUser: CurrentUser,
) {

    @PutMapping("/{hikerId}")
    fun updateHiker(
        @PathVariable hikerId: UUID,
        @RequestBody request: UpdateHikerRequest,
    ): ResponseEntity<Unit> {
        currentUser.id()
        val dto = HikerInfoDto(
            emailAddress = request.emailAddress.trim().lowercase(),
            firstName = request.firstName.trim(),
            lastName = request.lastName.trim(),
            phoneNum = request.phoneNum.trim(),
            homeAddress = AddressCreateDto(
                street = request.homeAddress.street.trim(),
                city = request.homeAddress.city.trim(),
                province = request.homeAddress.province.trim(),
                postalCode = request.homeAddress.postalCode.trim(),
            ),
            dateOfBirth = LocalDate.parse(request.dateOfBirth),
            emergencyContactName = request.emergencyContactName.trim(),
            emergencyContactNum = request.emergencyContactNum.trim(),
            skillLevel = request.skillLevel,
        )
        if (!updateHiker.updateHiker(hikerId, dto)) {
            throw ApiException.notFound("Hiker")
        }
        return ResponseEntity.noContent().build()
    }

    @PutMapping("/{hikerId}/membership-status")
    @PreAuthorize("hasRole('ADMIN')")
    fun updateMembershipStatus(
        @PathVariable hikerId: UUID,
        @RequestBody request: UpdateMembershipStatusRequest,
    ): ResponseEntity<Unit> {
        val adminId = currentUser.id()
        if (!updateHiker.updateMembershipStatus(adminId, hikerId, StatusInfoDto(request.status))) {
            throw ApiException.notFound("Hiker")
        }
        return ResponseEntity.noContent().build()
    }

    @PutMapping("/{hikerId}/leader-certification")
    @PreAuthorize("hasRole('ADMIN')")
    fun recordLeaderCertification(
        @PathVariable hikerId: UUID,
        @RequestBody request: RecordLeaderCertificationRequest,
    ): ResponseEntity<Unit> {
        val adminId = currentUser.id()
        val dto = CertificationInfoDto(
            certificateNumber = request.certificateNumber.trim(),
            issueDate = LocalDate.parse(request.issueDate),
            expiryDate = LocalDate.parse(request.expiryDate),
            organizerLevel = request.organizerLevel,
        )
        if (!updateHiker.recordLeaderCertification(adminId, hikerId, dto)) {
            throw ApiException.notFound("Hiker")
        }
        return ResponseEntity.noContent().build()
    }
}
