package seg3102.carhms.domain.weathermanagement.factories.impl

import seg3102.carhms.domain.weathermanagement.entities.Temperature
import seg3102.carhms.domain.weathermanagement.entities.WeatherCondition
import seg3102.carhms.domain.weathermanagement.entities.WeatherForecast
import seg3102.carhms.domain.weathermanagement.factories.WeatherForecastFactory
import seg3102.carhms.domain.weathermanagement.services.WeatherData
import java.time.LocalDate
import java.util.UUID

class WeatherForecastFactoryImpl : WeatherForecastFactory {
    override fun createForecast(
        trailId: UUID,
        forecastDate: LocalDate,
        data: WeatherData
    ): WeatherForecast {
        return WeatherForecast(
            id = UUID.randomUUID(),
            trailId = trailId,
            forecastDate = forecastDate,
            retrievedDate = LocalDate.now(),
            condition = WeatherCondition(
                conditionType = data.conditionType,
                precipitationPredicted = data.precipitationPredicted
            ),
            temperature = Temperature(
                value = data.temperatureValue,
                unit = data.temperatureUnit
            )
        )
    }
}
