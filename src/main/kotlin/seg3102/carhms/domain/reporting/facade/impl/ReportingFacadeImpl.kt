package seg3102.carhms.domain.reporting.facade.impl

import seg3102.carhms.domain.hikemanagement.entities.Hike
import seg3102.carhms.domain.hikemanagement.entities.HikeStatus
import seg3102.carhms.domain.reporting.entities.Report
import seg3102.carhms.domain.reporting.facade.ReportingFacade
import seg3102.carhms.domain.reporting.valueobjects.Period
import seg3102.carhms.domain.reporting.valueobjects.Statistics
import java.time.LocalDate
import java.util.UUID

class ReportingFacadeImpl : ReportingFacade {
    override fun generate(trailId: UUID, period: Period, hikes: List<Hike>, generatedDate: LocalDate): Report {
        val matching = hikes.filter {
            it.trailId == trailId && it.schedule.startDate.toLocalDate() in period.startDate..period.endDate
        }
        val nonCancelled = matching.filter { it.status != HikeStatus.CANCELLED }
        return Report(UUID.randomUUID(), trailId, generatedDate, period, Statistics(
            numHikes = nonCancelled.size,
            numParticipants = nonCancelled.sumOf { it.confirmedSignUps().size },
            numCancelledHikes = matching.size - nonCancelled.size,
        ))
    }
}
