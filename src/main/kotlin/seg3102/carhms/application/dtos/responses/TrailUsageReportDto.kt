package seg3102.carhms.application.dtos.responses

import java.time.LocalDate
import java.util.UUID

data class ReportTrailDto(val id: UUID, val name: String)

data class TrailUsageReportDto(
    val trailId: UUID,
    val trailName: String,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val generatedDate: LocalDate,
    val numHikes: Int,
    val numParticipants: Int,
    val numCancelledHikes: Int,
)
