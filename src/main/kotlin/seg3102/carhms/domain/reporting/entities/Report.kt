package seg3102.carhms.domain.reporting.entities

import seg3102.carhms.domain.reporting.valueobjects.Period
import seg3102.carhms.domain.reporting.valueobjects.Statistics
import java.time.LocalDate
import java.util.UUID

class Report(
    val id: UUID,
    val trailId: UUID,
    val generatedDate: LocalDate,
    var period: Period,
    var statistics: Statistics
)
