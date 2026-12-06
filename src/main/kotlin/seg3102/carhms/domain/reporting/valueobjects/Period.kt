package seg3102.carhms.domain.reporting.valueobjects

import java.time.LocalDate

data class Period(
    val startDate: LocalDate,
    val endDate: LocalDate
) {
    init {
        require(!startDate.isAfter(endDate)) { "Start date must be on or before end date" }
    }
}

