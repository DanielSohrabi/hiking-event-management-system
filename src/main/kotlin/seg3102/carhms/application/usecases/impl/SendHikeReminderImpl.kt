package seg3102.carhms.application.usecases.impl

import seg3102.carhms.application.usecases.SendHikeReminder
import seg3102.carhms.domain.hikemanagement.entities.SignUpStatus
import seg3102.carhms.domain.hikemanagement.facade.HikeFacade
import seg3102.carhms.domain.notificationsystem.facade.NotificationFacade
import seg3102.carhms.domain.profilemanagement.facade.ProfileFacade
import seg3102.carhms.domain.trail.facade.TrailFacade
import seg3102.carhms.domain.weathermanagement.facade.WeatherFacade
import java.util.UUID

class SendHikeReminderImpl(
    private val hikeFacade: HikeFacade,
    private val trailFacade: TrailFacade,
    private val weatherFacade: WeatherFacade,
    private val profileFacade: ProfileFacade,
    private val notificationFacade: NotificationFacade
) : SendHikeReminder {

    override fun sendHikeReminder(hikeId: UUID): Boolean {
        val hike = hikeFacade.getHike(hikeId) ?: return false
        val trail = trailFacade.getTrail(hike.trailId) ?: return false
        val forecast = weatherFacade.getForecast(
            hike.trailId,
            hike.schedule,
            hike.meetingPoint
        )

        val confirmedSignUps = hike.signUps.filter { it.status == SignUpStatus.CONFIRMED }
        if (confirmedSignUps.isEmpty()) return false

        for (signUp in confirmedSignUps) {
            val email = profileFacade.getHikerEmailAddress(signUp.hikerId) ?: return false
            if (!notificationFacade.sendHikeReminder(
                    signUp.hikerId,
                    email,
                    hike,
                    trail,
                    forecast
                )
            ) {
                return false
            }
        }

        return true
    }
}
