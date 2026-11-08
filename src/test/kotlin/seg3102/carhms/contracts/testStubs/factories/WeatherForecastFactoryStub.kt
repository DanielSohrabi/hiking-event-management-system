package seg3102.carhms.contracts.testStubs.factories

import seg3102.carhms.domain.weathermanagement.entities.Temperature
import seg3102.carhms.domain.weathermanagement.entities.WeatherCondition
import seg3102.carhms.domain.weathermanagement.entities.WeatherForecast
import seg3102.carhms.domain.weathermanagement.factories.WeatherForecastFactory
import seg3102.carhms.domain.weathermanagement.services.WeatherData
import java.time.LocalDate
import java.util.UUID

class WeatherForecastFactoryStub : WeatherForecastFactory {
    override fun createForecast(
        trailId: UUID,
        forecastDate: LocalDate,
        data: WeatherData
    ) = WeatherForecast(
        UUID.randomUUID(),
        trailId,
        forecastDate,
        LocalDate.now(),
        WeatherCondition(data.conditionType, data.precipitationPredicted),
        Temperature(data.temperatureValue, data.temperatureUnit)
    )
}
