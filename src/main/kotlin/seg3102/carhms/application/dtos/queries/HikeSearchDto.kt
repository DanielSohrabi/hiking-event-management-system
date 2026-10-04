package application.dtos.queries

import java.time.LocalDate

data class HikeSearchDto(
    val trailName: String,
    val date: LocalDate,
    val difficulty: Int,
    val listAllOpenHikes: Boolean
)