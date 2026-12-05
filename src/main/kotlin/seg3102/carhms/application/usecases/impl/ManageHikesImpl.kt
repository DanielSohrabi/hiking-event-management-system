package seg3102.carhms.application.usecases.impl

import seg3102.carhms.application.services.HikeAccessService
import seg3102.carhms.application.usecases.*
import seg3102.carhms.domain.hikemanagement.entities.HikeStatus
import seg3102.carhms.domain.hikemanagement.facade.HikeFacade
import seg3102.carhms.domain.trail.facade.TrailFacade
import java.time.Clock
import java.time.LocalDateTime
import java.util.UUID

class ManageHikesImpl(private val hikes: HikeFacade, private val trailFacade: TrailFacade,
                      private val access: HikeAccessService, private val clock: Clock) : ManageHikes {
    override fun overview(userId: UUID): HikeManagement {
        access.requireSignedIn(userId)
        val admin = access.isAdministrator(userId)
        val now = LocalDateTime.now(clock)
        return HikeManagement(access.organizerQualification(userId) != null, admin,
            hikes.getAllHikes().filter { admin || it.creatorId == userId }.map { hike ->
                ManagedHike(hike.id, hike.title, hike.description,
                    trailFacade.getTrail(hike.trailId)?.name ?: "Unavailable trail", hike.schedule.startDate,
                    hike.schedule.registrationDeadline, hike.schedule.duration.toMinutes(), hike.capacity,
                    hike.remainingSpots, hike.difficulty, hike.status.name, hike.meetingPoint.latitude,
                    hike.meetingPoint.longitude, hike.status != HikeStatus.CANCELLED && now < hike.schedule.startDate,
                    hike.cancellation?.reason)
            })
    }

    override fun trails(userId: UUID): List<TrailOption> {
        access.requireSignedIn(userId)
        check(access.organizerQualification(userId) != null) { "Approved organizer required" }
        return trailFacade.getAllTrails().map { trail ->
            TrailOption(trail.id, trail.name, trail.difficulty.name,
                "${trail.openSeason.startMonth} – ${trail.openSeason.endMonth}",
                trail.trailRoute.startingLatitude, trail.trailRoute.startingLongitude, trail.hikingPermitted)
        }.sortedBy { it.name }
    }
}
