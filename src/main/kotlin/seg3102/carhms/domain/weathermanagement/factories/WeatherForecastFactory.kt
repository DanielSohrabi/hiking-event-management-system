package seg3102.carhms.domain.weathermanagement.factories

import seg3102.carhms.domain.weathermanagement.entities.WeatherForecast
import seg3102.carhms.domain.weathermanagement.services.WeatherData
import java.time.LocalDate
import java.util.UUID

interface WeatherForecastFactory {
    fun createForecast(
        trailId: UUID,
        forecastDate: LocalDate,
        data: WeatherData
    ): WeatherForecast
}
