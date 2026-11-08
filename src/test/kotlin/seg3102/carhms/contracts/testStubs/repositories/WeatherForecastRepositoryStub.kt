package seg3102.carhms.contracts.testStubs.repositories

import seg3102.carhms.domain.weathermanagement.entities.WeatherForecast
import seg3102.carhms.domain.weathermanagement.repositories.WeatherForecastRepository

class WeatherForecastRepositoryStub : WeatherForecastRepository {
    val forecasts = mutableListOf<WeatherForecast>()

    override fun save(forecast: WeatherForecast) {
        forecasts.add(forecast)
    }
}
