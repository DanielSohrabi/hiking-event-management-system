package seg3102.carhms.domain.weathermanagement.facade

import seg3102.carhms.domain.hikemanagement.valueobjects.HikeSchedule
import seg3102.carhms.domain.hikemanagement.valueobjects.MeetingPoint
import seg3102.carhms.domain.weathermanagement.entities.WeatherForecast
import java.util.UUID

interface WeatherFacade {
    fun getForecast(
        trailId: UUID,
        schedule: HikeSchedule,
        meetingPoint: MeetingPoint
    ): WeatherForecast?
}
