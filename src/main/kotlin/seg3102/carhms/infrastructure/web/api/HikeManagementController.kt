package seg3102.carhms.infrastructure.web.api

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.*
import seg3102.carhms.application.dtos.queries.HikeCreateDto
import seg3102.carhms.application.usecases.*
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.UUID

data class CreateHikeRequest(val title: String, val description: String, val trailId: UUID,
    val startDate: LocalDate, val startTime: LocalTime, val durationMinutes: Long,
    val registrationDeadline: LocalDateTime, val capacity: Int)
data class CancelHikeRequest(val reason: String)

@RestController
class HikeManagementController(private val create: CreateHike, private val cancel: CancelHike,
                               private val manage: ManageHikes, private val currentUser: CurrentUser) {
    @GetMapping("/api/manage/hikes")
    @Transactional(readOnly = true)
    fun overview() = manage.overview(currentUser.id())

    @GetMapping("/api/manage/trails")
    @Transactional(readOnly = true)
    fun trails() = manage.trails(currentUser.id())

    @PostMapping("/api/hikes")
    @Transactional
    fun create(@RequestBody request: CreateHikeRequest): ResponseEntity<Map<String, UUID>> =
        ResponseEntity.status(HttpStatus.CREATED).body(mapOf("id" to create.createHike(currentUser.id(),
            HikeCreateDto(request.title.trim(), request.description.trim(), request.trailId, request.startDate,
                request.startTime, Duration.ofMinutes(request.durationMinutes), request.registrationDeadline, request.capacity))))

    @PostMapping("/api/hikes/{id}/cancel")
    @Transactional
    fun cancel(@PathVariable id: UUID, @RequestBody request: CancelHikeRequest): Map<String, Boolean> =
        mapOf("cancelled" to cancel.cancelHike(currentUser.id(), id, request.reason.trim()))

    @ExceptionHandler(IllegalStateException::class)
    fun forbidden(exception: IllegalStateException): ResponseEntity<ApiError> =
        ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiError("FORBIDDEN", exception.message ?: "Access denied", null))
}
