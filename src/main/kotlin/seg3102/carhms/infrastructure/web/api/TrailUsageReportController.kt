package seg3102.carhms.infrastructure.web.api

import org.springframework.dao.DataAccessException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.*
import seg3102.carhms.application.usecases.GenerateTrailUsageReport
import java.time.LocalDate
import java.util.UUID

@RestController
@RequestMapping("/api/admin/reports/trail-usage")
@PreAuthorize("hasRole('ADMIN')")
class TrailUsageReportController(
    private val reports: GenerateTrailUsageReport,
    private val currentUser: CurrentUser,
) {
    @GetMapping("/trails")
    @Transactional(readOnly = true)
    fun trails() = reports.trails(currentUser.id())

    @GetMapping
    @Transactional(readOnly = true)
    fun generate(@RequestParam trailId: UUID, @RequestParam startDate: LocalDate, @RequestParam endDate: LocalDate) =
        reports.generateTrailUsageReport(currentUser.id(), trailId, startDate, endDate)

    @ExceptionHandler(IllegalStateException::class)
    fun forbidden(exception: IllegalStateException): ResponseEntity<ApiError> =
        ResponseEntity.status(HttpStatus.FORBIDDEN)
            .body(ApiError("FORBIDDEN", exception.message ?: "Access denied", null))

    @ExceptionHandler(DataAccessException::class)
    fun unavailable(): ResponseEntity<ApiError> =
        ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
            .body(ApiError("REPORT_UNAVAILABLE", "Report data is unavailable. Please try again.", null))
}
