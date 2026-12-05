package seg3102.carhms.application.usecases.impl

import seg3102.carhms.application.usecases.BrowseHikes
import seg3102.carhms.application.dtos.queries.HikeQueryDto
import seg3102.carhms.application.dtos.queries.HikeResultDto
import seg3102.carhms.application.dtos.queries.SkillLevel
import seg3102.carhms.domain.hikemanagement.facade.HikeFacade
import seg3102.carhms.domain.hikemanagement.entities.SignUpStatus
import seg3102.carhms.domain.profilemanagement.facade.ProfileFacade
import seg3102.carhms.domain.trail.facade.TrailFacade
import java.util.UUID

class BrowseHikesImpl(
    private val profileFacade: ProfileFacade,
    private val hikeFacade: HikeFacade,
    private val trailFacade: TrailFacade,
) : BrowseHikes {
    override fun browseHikes(hikerId: UUID?, hikeQuery: HikeQueryDto): List<HikeResultDto>? {
        val skillLevel: SkillLevel? = hikerId?.let(profileFacade::getHikerSkillLevel)
        val hikes = hikeFacade.queryHike(hikeQuery, skillLevel) ?: return null

        return hikes.map { hike ->
            val trail = checkNotNull(trailFacade.getTrail(hike.trailId)) {
                "Trail ${hike.trailId} was not found for hike ${hike.id}"
            }
            val organizer = checkNotNull(profileFacade.getHikerByUserAccountId(hike.creatorId)) {
                "Organizer profile for account ${hike.creatorId} was not found for hike ${hike.id}"
            }

            HikeResultDto(
                id = hike.id,
                title = hike.title,
                description = hike.description,
                trailName = trail.name,
                difficulty = hike.difficulty,
                meetingPointName = "${trail.name} trailhead",
                startDateTime = hike.schedule.startDate,
                durationMinutes = hike.schedule.duration.toMinutes(),
                registrationDeadline = hike.schedule.registrationDeadline,
                organizerName = "${organizer.firstName} ${organizer.lastName}",
                status = hike.status.name,
                capacity = hike.capacity,
                remainingSpots = hike.remainingSpots,
                isOrganizer = hikerId != null && hikerId == organizer.id,
                isParticipating = hikerId != null && hike.snapshotSignUps().any {
                    it.hikerId == hikerId &&
                        (it.status == SignUpStatus.CONFIRMED || it.status == SignUpStatus.WAITLISTED)
                },
            )
        }
    }
}