package seg3102.carhms.infrastructure.web.api

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import jakarta.servlet.http.HttpServletRequest
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import seg3102.carhms.application.dtos.queries.AddressCreateDto
import seg3102.carhms.application.dtos.queries.HikerCreateDto
import seg3102.carhms.application.dtos.queries.SkillLevel
import seg3102.carhms.application.usecases.RegisterHiker
import seg3102.carhms.application.usecases.SignOut
import seg3102.carhms.infrastructure.security.UserDetailsImpl
import seg3102.carhms.infrastructure.security.UserDetailsServiceImpl
import seg3102.carhms.infrastructure.security.jwt.JwtService
import java.time.LocalDate

data class LoginRequest(
    val email: String,
    val password: String,
)

data class AddressRequest(
    val street: String,
    val city: String,
    val province: String,
    val postalCode: String,
)

data class RegisterHikerRequest(
    val email: String,
    val invitationCode: String,
    val password: String,
    val firstName: String,
    val lastName: String,
    val phoneNumber: String,
    val homeAddress: AddressRequest,
    val dateOfBirth: String,
    val emergencyContactName: String,
    val emergencyContactPhone: String,
    val skillLevel: SkillLevel,
    val legalGuardianName: String? = null,
)

data class AuthResponse(
    val token: String,
    val userId: String,
    val email: String,
    val role: String,
    val organizer: Boolean = false,
)

data class CurrentUserResponse(
    val userId: String,
    val email: String,
    val role: String,
    val organizer: Boolean = false,
)

@RestController
@RequestMapping("/api/auth")
class AuthApiController(
    private val authenticationManager: AuthenticationManager,
    private val jwtService: JwtService,
    private val registerHiker: RegisterHiker,
    private val userDetailsService: UserDetailsServiceImpl,
    private val currentUser: CurrentUser,
    private val hikeAccess: seg3102.carhms.application.services.HikeAccessService,
    private val signOut: SignOut,
) {

    @PostMapping("/login")
    fun login(@RequestBody request: LoginRequest): ResponseEntity<AuthResponse> {
        val authentication = authenticationManager.authenticate(
            UsernamePasswordAuthenticationToken(request.email.trim(), request.password),
        )
        val userDetails = authentication.principal as UserDetailsImpl
        return ResponseEntity.ok(buildAuthResponse(userDetails))
    }

    @PostMapping("/register")
    @Transactional
    fun register(@RequestBody request: RegisterHikerRequest): ResponseEntity<AuthResponse> {
        val normalizedEmail = request.email.trim().lowercase()
        val dateOfBirth = LocalDate.parse(request.dateOfBirth)

        val dto = HikerCreateDto(
            email = normalizedEmail,
            invitationCode = request.invitationCode.trim(),
            password = request.password,
            firstname = request.firstName.trim(),
            lastname = request.lastName.trim(),
            phoneNumber = request.phoneNumber.trim(),
            homeAddress = AddressCreateDto(
                street = request.homeAddress.street.trim(),
                city = request.homeAddress.city.trim(),
                province = request.homeAddress.province.trim(),
                postalCode = request.homeAddress.postalCode.trim(),
            ),
            dateOfBirth = dateOfBirth,
            emergencyContactName = request.emergencyContactName.trim(),
            emergencyContactPhone = request.emergencyContactPhone.trim(),
            skillLevel = request.skillLevel,
            legalGuardianName = request.legalGuardianName?.trim(),
        )

        registerHiker.registerHiker(dto)
            ?: throw ApiException(HttpStatus.BAD_REQUEST, "REGISTRATION_REJECTED", "Invalid invitation code or email already registered")

        val userDetails = userDetailsService.loadUserByUsername(normalizedEmail) as UserDetailsImpl
        return ResponseEntity.status(HttpStatus.CREATED).body(buildAuthResponse(userDetails))
    }

    @GetMapping("/me")
    fun me(): ResponseEntity<CurrentUserResponse> {
        val principal = currentUser.principal()
        return ResponseEntity.ok(
            CurrentUserResponse(
                userId = principal.id.toString(),
                email = principal.username,
                role = principal.role.name,
                organizer = hikeAccess.organizerQualification(principal.id) != null,
            ),
        )
    }

    @PostMapping("/logout")
    fun logout(request: HttpServletRequest): ResponseEntity<Unit> {
        val token = request.getHeader("Authorization")
            ?.takeIf { it.startsWith("Bearer ") }
            ?.substringAfter("Bearer ")
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: throw ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Authentication required")

        signOut.signOut(token, jwtService.extractExpiration(token))
        return ResponseEntity.noContent().build()
    }

    private fun buildAuthResponse(userDetails: UserDetailsImpl): AuthResponse =
        AuthResponse(
            token = jwtService.generateToken(userDetails),
            userId = userDetails.id.toString(),
            email = userDetails.username,
            role = userDetails.role.name,
            organizer = hikeAccess.organizerQualification(userDetails.id) != null,
        )
}
