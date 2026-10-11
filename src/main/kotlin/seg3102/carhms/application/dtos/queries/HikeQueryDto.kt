package seg3102.carhms.application.dtos.queries

import java.time.LocalDate

data class HikeQueryDto(
    val trailName: String? = null,
    val date: LocalDate? = null,
    val difficulty: Int? = null,
)
