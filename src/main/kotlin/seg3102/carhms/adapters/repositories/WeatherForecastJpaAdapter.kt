package seg3102.carhms.adapters.repositories

import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import seg3102.carhms.adapters.repositories.converters.WeatherForecastJpaConverter
import seg3102.carhms.domain.weathermanagement.entities.WeatherForecast
import seg3102.carhms.domain.weathermanagement.repositories.WeatherForecastRepository
import seg3102.carhms.infrastructure.jpa.dao.WeatherForecastJpaRepository

@Component
class WeatherForecastJpaAdapter(
    private val forecastRepository: WeatherForecastJpaRepository,
    private val weatherForecastJpaConverter: WeatherForecastJpaConverter
) : WeatherForecastRepository {

    @Transactional
    override fun save(forecast: WeatherForecast) {
        forecastRepository.save(weatherForecastJpaConverter.toJpa(forecast))
    }
}
