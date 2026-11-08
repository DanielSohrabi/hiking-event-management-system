package seg3102.carhms.domain.weathermanagement.entities

import java.time.LocalDate
import java.util.UUID

data class WeatherForecast(
    val id: UUID,
    val trailId: UUID,
    val forecastDate: LocalDate,
    val retrievedDate: LocalDate,
    val condition: WeatherCondition,
    val temperature: Temperature
)
