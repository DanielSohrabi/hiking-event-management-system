package seg3102.carhms.application.usecases

import seg3102.carhms.application.dtos.responses.ReportTrailDto
import seg3102.carhms.application.dtos.responses.TrailUsageReportDto
import java.time.LocalDate
import java.util.UUID

interface GenerateTrailUsageReport {
    fun trails(userId: UUID): List<ReportTrailDto>
    fun generateTrailUsageReport(userId: UUID, trailId: UUID, startDate: LocalDate, endDate: LocalDate): TrailUsageReportDto
}
