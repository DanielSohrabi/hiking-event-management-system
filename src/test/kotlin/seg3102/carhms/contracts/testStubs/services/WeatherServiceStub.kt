package seg3102.carhms.contracts.testStubs.services

import seg3102.carhms.domain.hikemanagement.valueobjects.MeetingPoint
import seg3102.carhms.domain.weathermanagement.services.WeatherData
import seg3102.carhms.domain.weathermanagement.services.WeatherService
import java.time.LocalDateTime

class WeatherServiceStub : WeatherService {
    var data: WeatherData? = WeatherData("Clear", false, 20.0, "C")

    override fun getForecast(
        meetingPoint: MeetingPoint,
        startDate: LocalDateTime
    ): WeatherData? = data
}
