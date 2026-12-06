package seg3102.carhms.application.usecases.impl

import seg3102.carhms.application.dtos.responses.ReportTrailDto
import seg3102.carhms.application.dtos.responses.TrailUsageReportDto
import seg3102.carhms.application.services.HikeAccessService
import seg3102.carhms.application.usecases.GenerateTrailUsageReport
import seg3102.carhms.domain.hikemanagement.facade.HikeFacade
import seg3102.carhms.domain.reporting.facade.ReportingFacade
import seg3102.carhms.domain.reporting.valueobjects.Period
import seg3102.carhms.domain.trail.facade.TrailFacade
import java.time.Clock
import java.time.LocalDate
import java.util.UUID

class GenerateTrailUsageReportImpl(
    private val hikes: HikeFacade,
    private val trails: TrailFacade,
    private val reporting: ReportingFacade,
    private val access: HikeAccessService,
    private val clock: Clock,
) : GenerateTrailUsageReport {
    override fun trails(userId: UUID): List<ReportTrailDto> {
        requireAdministrator(userId)
        return trails.getAllTrails().map { ReportTrailDto(it.id, it.name) }.sortedBy { it.name }
    }

    override fun generateTrailUsageReport(
        userId: UUID, trailId: UUID, startDate: LocalDate, endDate: LocalDate,
    ): TrailUsageReportDto {
        requireAdministrator(userId)
        val period = Period(startDate, endDate)
        val trail = requireNotNull(trails.getTrail(trailId)) { "Select an existing trail" }
        val report = reporting.generate(trailId, period, hikes.getAllHikes(), LocalDate.now(clock))
        return TrailUsageReportDto(trailId, trail.name, startDate, endDate, report.generatedDate,
            report.statistics.numHikes, report.statistics.numParticipants, report.statistics.numCancelledHikes)
    }

    private fun requireAdministrator(userId: UUID) {
        access.requireSignedIn(userId)
        check(access.isAdministrator(userId)) { "Administrator access required" }
    }
}
