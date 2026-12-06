package seg3102.carhms.infrastructure.web.api

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.*
import seg3102.carhms.application.dtos.queries.HikeCreateDto
import seg3102.carhms.application.dtos.queries.SignUpHikeDto
import seg3102.carhms.application.dtos.queries.SignUpHikeResultDto
import seg3102.carhms.application.usecases.*
import seg3102.carhms.infrastructure.security.credentials.ERole
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.UUID

data class CreateHikeRequest(val title: String, val description: String, val trailId: UUID,
    val startDate: LocalDate, val startTime: LocalTime, val durationMinutes: Long,
    val registrationDeadline: LocalDateTime, val capacity: Int,
    val meetingLatitude: Double? = null, val meetingLongitude: Double? = null)
data class CancelHikeRequest(val reason: String)

@RestController
class HikeManagementController(private val create: CreateHike, private val cancel: CancelHike,
                               private val cancelSignUp: CancelSignUp,
                               private val manage: ManageHikes, private val currentUser: CurrentUser,
                               private val signUpForHike: SignUpForHike) {
    @GetMapping("/api/manage/hikes")
    @Transactional(readOnly = true)
    fun overview() = manage.overview(currentUser.id())

    @GetMapping("/api/manage/signups")
    @Transactional(readOnly = true)
    fun signUps(): List<SignedUpHike> {
        if (currentUser.role() != ERole.ROLE_HIKER) {
            throw ApiException(HttpStatus.FORBIDDEN, "HIKER_REQUIRED", "Only signed-in hikers have hike sign-ups")
        }
        return manage.signUps(currentUser.id())
    }

    @GetMapping("/api/manage/trails")
    @Transactional(readOnly = true)
    fun trails() = manage.trails(currentUser.id())

    @PostMapping("/api/hikes")
    @Transactional
    fun create(@RequestBody request: CreateHikeRequest): ResponseEntity<Map<String, UUID>> =
        ResponseEntity.status(HttpStatus.CREATED).body(mapOf("id" to create.createHike(currentUser.id(),
            HikeCreateDto(request.title.trim(), request.description.trim(), request.trailId, request.startDate,
                request.startTime, Duration.ofMinutes(request.durationMinutes), request.registrationDeadline, request.capacity,
                request.meetingLatitude, request.meetingLongitude))))

    @PostMapping("/api/hikes/{hikeId}/signups")
    @Transactional
    fun signUp(@PathVariable hikeId: UUID): ResponseEntity<SignUpHikeResultDto> {
        if (currentUser.role() != ERole.ROLE_HIKER) {
            throw ApiException(HttpStatus.FORBIDDEN, "HIKER_REQUIRED", "Only signed-in hikers can sign up")
        }
        val result = signUpForHike.signUpForHike(
            SignUpHikeDto(hikeId.toString(), currentUser.id().toString()),
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(result)
    }

    @PostMapping("/api/hikes/{id}/cancel")
    @Transactional
    fun cancel(@PathVariable id: UUID, @RequestBody request: CancelHikeRequest): Map<String, Boolean> =
        mapOf("cancelled" to cancel.cancelHike(currentUser.id(), id, request.reason.trim()))

    @DeleteMapping("/api/hikes/{hikeId}/signups/{signUpId}")
    @Transactional
    fun cancelSignUp(
        @PathVariable hikeId: UUID,
        @PathVariable signUpId: UUID,
    ): ResponseEntity<Unit> {
        if (currentUser.role() != ERole.ROLE_HIKER) {
            throw ApiException(HttpStatus.FORBIDDEN, "HIKER_REQUIRED", "Only signed-in hikers can cancel a sign-up")
        }
        val ownsSignUp = manage.signUps(currentUser.id()).any {
            it.hikeId == hikeId && it.signUpId == signUpId
        }
        if (!ownsSignUp) {
            throw ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Access denied")
        }
        if (!cancelSignUp.cancelSignUp(hikeId, signUpId)) {
            throw ApiException(
                HttpStatus.CONFLICT,
                "CANCEL_SIGNUP_REJECTED",
                "The sign-up could not be cancelled",
            )
        }
        return ResponseEntity.noContent().build()
    }

    @ExceptionHandler(IllegalStateException::class)
    fun forbidden(exception: IllegalStateException): ResponseEntity<ApiError> =
        ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiError("FORBIDDEN", exception.message ?: "Access denied", null))
}
