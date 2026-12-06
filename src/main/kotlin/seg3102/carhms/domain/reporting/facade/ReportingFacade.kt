package seg3102.carhms.domain.reporting.facade

import seg3102.carhms.domain.hikemanagement.entities.Hike
import seg3102.carhms.domain.reporting.entities.Report
import seg3102.carhms.domain.reporting.valueobjects.Period
import java.time.LocalDate
import java.util.UUID

interface ReportingFacade {
    fun generate(trailId: UUID, period: Period, hikes: List<Hike>, generatedDate: LocalDate): Report
}
