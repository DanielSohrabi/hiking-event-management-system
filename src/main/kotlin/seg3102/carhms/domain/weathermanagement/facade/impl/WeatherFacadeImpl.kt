package seg3102.carhms.domain.weathermanagement.facade.impl

import seg3102.carhms.domain.hikemanagement.valueobjects.HikeSchedule
import seg3102.carhms.domain.hikemanagement.valueobjects.MeetingPoint
import seg3102.carhms.domain.weathermanagement.entities.WeatherForecast
import seg3102.carhms.domain.weathermanagement.facade.WeatherFacade
import seg3102.carhms.domain.weathermanagement.factories.WeatherForecastFactory
import seg3102.carhms.domain.weathermanagement.repositories.WeatherForecastRepository
import seg3102.carhms.domain.weathermanagement.services.WeatherService
import java.util.UUID

class WeatherFacadeImpl(
    private val weatherService: WeatherService,
    private val weatherForecastFactory: WeatherForecastFactory,
    private val weatherForecastRepository: WeatherForecastRepository
) : WeatherFacade {

    override fun getForecast(
        trailId: UUID,
        schedule: HikeSchedule,
        meetingPoint: MeetingPoint
    ): WeatherForecast? {
        val data = weatherService.getForecast(meetingPoint, schedule.startDate) ?: return null
        val forecast = weatherForecastFactory.createForecast(
            trailId,
            schedule.startDate.toLocalDate(),
            data
        )
        weatherForecastRepository.save(forecast)
        return forecast
    }
}
