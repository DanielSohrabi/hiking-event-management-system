package seg3102.carhms.infrastructure.web.api

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.GetMapping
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
import seg3102.carhms.application.dtos.responses.HikerViewDto
import seg3102.carhms.application.usecases.UpdateHiker
import seg3102.carhms.application.usecases.ViewHiker
import seg3102.carhms.infrastructure.security.credentials.ERole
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
    private val viewHiker: ViewHiker,
    private val currentUser: CurrentUser,
) {

    @GetMapping("/me")
    @PreAuthorize("hasRole('HIKER')")
    @Transactional(readOnly = true)
    fun getMyProfile(): ResponseEntity<HikerViewDto> {
        val hiker = viewHiker.getHikerByUserAccountId(currentUser.id())
            ?: throw ApiException.notFound("Hiker")
        return ResponseEntity.ok(hiker)
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('HIKER')")
    @Transactional
    fun updateMyProfile(@RequestBody request: UpdateHikerRequest): ResponseEntity<Unit> {
        val hiker = viewHiker.getHikerByUserAccountId(currentUser.id())
            ?: throw ApiException.notFound("Hiker")
        if (!updateHiker.updateHiker(hiker.id, toHikerInfoDto(request, hiker.email))) {
            throw ApiException.notFound("Hiker")
        }
        return ResponseEntity.noContent().build()
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    fun listHikers(): ResponseEntity<List<HikerViewDto>> =
        ResponseEntity.ok(viewHiker.getAllHikers())

    @GetMapping("/{hikerId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    fun getHiker(@PathVariable hikerId: UUID): ResponseEntity<HikerViewDto> {
        val hiker = viewHiker.getHiker(hikerId)
            ?: throw ApiException.notFound("Hiker")
        return ResponseEntity.ok(hiker)
    }

    @PutMapping("/{hikerId}")
    @Transactional
    fun updateHiker(
        @PathVariable hikerId: UUID,
        @RequestBody request: UpdateHikerRequest,
    ): ResponseEntity<Unit> {
        val existing = viewHiker.getHiker(hikerId)
            ?: throw ApiException.notFound("Hiker")
        if (currentUser.role() != ERole.ROLE_ADMIN && existing.userAccountId != currentUser.id()) {
            throw ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Access denied")
        }
        if (!updateHiker.updateHiker(hikerId, toHikerInfoDto(request, existing.email))) {
            throw ApiException.notFound("Hiker")
        }
        return ResponseEntity.noContent().build()
    }

    @PutMapping("/{hikerId}/membership-status")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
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
    @Transactional
    fun recordLeaderCertification(
        @PathVariable hikerId: UUID,
        @RequestBody request: RecordLeaderCertificationRequest,
    ): ResponseEntity<Unit> {
        val adminId = currentUser.id()
        require(request.certificateNumber.isNotBlank()) { "Certificate number is required" }
        val issueDate = LocalDate.parse(request.issueDate)
        val expiryDate = LocalDate.parse(request.expiryDate)
        require(expiryDate.isAfter(issueDate)) { "Expiry date must be after issue date" }
        val dto = CertificationInfoDto(
            certificateNumber = request.certificateNumber.trim(),
            issueDate = issueDate,
            expiryDate = expiryDate,
            organizerLevel = request.organizerLevel,
        )
        if (!updateHiker.recordLeaderCertification(adminId, hikerId, dto)) {
            throw ApiException.notFound("Hiker")
        }
        return ResponseEntity.noContent().build()
    }

    private fun toHikerInfoDto(request: UpdateHikerRequest, existingEmail: String): HikerInfoDto {
        val email = existingEmail.trim().lowercase()
        val firstName = request.firstName.trim()
        val lastName = request.lastName.trim()
        val phoneNum = request.phoneNum.trim()
        val street = request.homeAddress.street.trim()
        val city = request.homeAddress.city.trim()
        val province = request.homeAddress.province.trim()
        val postalCode = request.homeAddress.postalCode.trim()
        val emergencyContactName = request.emergencyContactName.trim()
        val emergencyContactNum = request.emergencyContactNum.trim()

        require(email.isNotEmpty() && email.contains('@')) { "Valid email address is required" }
        require(firstName.isNotEmpty()) { "First name is required" }
        require(lastName.isNotEmpty()) { "Last name is required" }
        require(phoneNum.isNotEmpty()) { "Phone number is required" }
        require(street.isNotEmpty()) { "Street is required" }
        require(city.isNotEmpty()) { "City is required" }
        require(province.isNotEmpty()) { "Province is required" }
        require(postalCode.isNotEmpty()) { "Postal code is required" }
        require(PostalCode.isValid(postalCode)) { PostalCode.MESSAGE }
        val dateOfBirth = LocalDate.parse(request.dateOfBirth)
        require(!dateOfBirth.isAfter(LocalDate.now())) { "Date of birth cannot be in the future" }
        require(emergencyContactName.isNotEmpty()) { "Emergency contact name is required" }
        require(emergencyContactNum.isNotEmpty()) { "Emergency contact phone is required" }

        return HikerInfoDto(
            emailAddress = email,
            firstName = firstName,
            lastName = lastName,
            phoneNum = phoneNum,
            homeAddress = AddressCreateDto(
                street = street,
                city = city,
                province = province,
                postalCode = PostalCode.format(postalCode),
            ),
            dateOfBirth = dateOfBirth,
            emergencyContactName = emergencyContactName,
            emergencyContactNum = emergencyContactNum,
            skillLevel = request.skillLevel,
        )
    }
}
