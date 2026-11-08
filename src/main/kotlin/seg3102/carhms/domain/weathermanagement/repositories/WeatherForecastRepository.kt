package seg3102.carhms.domain.weathermanagement.repositories

import seg3102.carhms.domain.weathermanagement.entities.WeatherForecast

interface WeatherForecastRepository {
    fun save(forecast: WeatherForecast)
}
