package seg3102.carhms.domain.weathermanagement.services

import seg3102.carhms.domain.hikemanagement.valueobjects.MeetingPoint
import java.time.LocalDateTime

interface WeatherService {
    fun getForecast(meetingPoint: MeetingPoint, startDate: LocalDateTime): WeatherData?
}

data class WeatherData(
    val conditionType: String,
    val precipitationPredicted: Boolean,
    val temperatureValue: Double,
    val temperatureUnit: String
)
