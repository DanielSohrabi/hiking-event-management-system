package seg3102.carhms.application.usecases.impl

import seg3102.carhms.application.usecases.BrowseHikes
import seg3102.carhms.application.dtos.queries.HikeQueryDto
import seg3102.carhms.application.dtos.queries.HikeResultDto
import seg3102.carhms.application.services.TrailMapService
import seg3102.carhms.domain.hikemanagement.facade.HikeFacade
import seg3102.carhms.domain.hikemanagement.entities.SignUpStatus
import seg3102.carhms.domain.profilemanagement.facade.ProfileFacade
import seg3102.carhms.domain.trail.facade.TrailFacade
import java.util.UUID

class BrowseHikesImpl(
    private val profileFacade: ProfileFacade,
    private val hikeFacade: HikeFacade,
    private val trailFacade: TrailFacade,
    private val trailMapService: TrailMapService,
) : BrowseHikes {
    override fun browseHikes(accountId: UUID?, hikeQuery: HikeQueryDto): List<HikeResultDto> {
        val hiker = accountId?.let(profileFacade::getHikerByUserAccountId)
        val hikes = hikeFacade.queryHike(hikeQuery, hiker?.skillLevel) ?: return emptyList()

        return hikes.map { hike ->
            val trail = trailFacade.getTrail(hike.trailId)
            val organizer = profileFacade.getHikerByUserAccountId(hike.creatorId)
            val signUp = hiker?.let { viewer ->
                hike.snapshotSignUps().find {
                    it.hikerId == viewer.id &&
                        (it.status == SignUpStatus.CONFIRMED || it.status == SignUpStatus.WAITLISTED)
                }
            }

            HikeResultDto(
                id = hike.id,
                title = hike.title,
                description = hike.description,
                trailName = trail?.name ?: "Unknown trail",
                difficulty = hike.difficulty,
                meetingPointName = trail?.let { "${it.name} trailhead (approximate)" }
                    ?: "Unknown meeting point (approximate)",
                startDateTime = hike.schedule.startDate,
                durationMinutes = hike.schedule.duration.toMinutes(),
                registrationDeadline = hike.schedule.registrationDeadline,
                organizerName = organizer?.let { "${it.firstName} ${it.lastName}" } ?: "Unknown organizer",
                status = hike.status.name,
                capacity = hike.capacity,
                remainingSpots = hike.remainingSpots,
                isOrganizer = accountId != null && accountId == hike.creatorId,
                isParticipating = signUp != null,
                userSignUpStatus = signUp?.status?.name,
                userWaitlistPosition = signUp
                    ?.takeIf { it.status == SignUpStatus.WAITLISTED }
                    ?.let { hike.getWaitlistPosition(it.id) },
                routePoints = trailMapService.routePoints(hike.trailId),
                meetingLatitude = hike.meetingPoint.latitude,
                meetingLongitude = hike.meetingPoint.longitude,
            )
        }
    }
}