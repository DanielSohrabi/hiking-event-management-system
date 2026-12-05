package seg3102.carhms.infrastructure.web.api

import org.springframework.http.HttpStatus
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController
import seg3102.carhms.application.dtos.queries.HikeQueryDto
import seg3102.carhms.application.usecases.BrowseHikes
import seg3102.carhms.domain.hikemanagement.entities.Hike
import seg3102.carhms.domain.hikemanagement.entities.SignUpStatus
import seg3102.carhms.domain.trail.facade.TrailFacade
import seg3102.carhms.domain.profilemanagement.facade.ProfileFacade
import java.time.LocalDateTime
import java.util.UUID

data class HikeBrowseResponse(
    val id: UUID,
    val title: String,
    val description: String,
    val trailName: String,
    val startDate: LocalDateTime,
    val registrationDeadline: LocalDateTime,
    val durationMinutes: Long,
    val capacity: Int,
    val remainingSpots: Int,
    val difficulty: String,
    val status: String,
    val latitude: Double,
    val longitude: Double,
    val userSignUpStatus: String?,
    val userWaitlistPosition: Int?,
)

@RestController
class HikeBrowseController(
    private val browseHikes: BrowseHikes,
    private val trailFacade: TrailFacade,
    private val currentUser: CurrentUser,
    private val profileFacade: ProfileFacade,
) {
    @GetMapping("/api/hikes")
    @Transactional(readOnly = true)
    fun browse(): List<HikeBrowseResponse> {
        val userId = currentUser.optionalId()
        val hikerId = userId?.let { profileFacade.getUserByAccountId(it)?.id }
        return browseHikes.browseHikes(userId, HikeQueryDto())
            .orEmpty()
            .map { toResponse(it, hikerId) }
    }

    @GetMapping("/api/hikes/{hikeId}")
    @Transactional(readOnly = true)
    fun details(@PathVariable hikeId: UUID): HikeBrowseResponse {
        val userId = currentUser.optionalId()
        val hikerId = userId?.let { profileFacade.getUserByAccountId(it)?.id }
        return browseHikes.browseHikes(userId, HikeQueryDto())
            .orEmpty()
            .firstOrNull { it.id == hikeId }
            ?.let { toResponse(it, hikerId) }
            ?: throw ApiException(HttpStatus.NOT_FOUND, "HIKE_NOT_FOUND", "This hike is not available for sign-up")
    }

    private fun toResponse(hike: Hike, hikerId: UUID?): HikeBrowseResponse {
        val signUp = hikerId?.let { id ->
            hike.snapshotSignUps().find {
                it.hikerId == id &&
                    (it.status == SignUpStatus.CONFIRMED || it.status == SignUpStatus.WAITLISTED)
            }
        }
        return HikeBrowseResponse(
            id = hike.id,
            title = hike.title,
            description = hike.description,
            trailName = trailFacade.getTrail(hike.trailId)?.name ?: "Unavailable trail",
            startDate = hike.schedule.startDate,
            registrationDeadline = hike.schedule.registrationDeadline,
            durationMinutes = hike.schedule.duration.toMinutes(),
            capacity = hike.capacity,
            remainingSpots = hike.remainingSpots,
            difficulty = hike.difficulty,
            status = hike.status.name,
            latitude = hike.meetingPoint.latitude,
            longitude = hike.meetingPoint.longitude,
            userSignUpStatus = signUp?.status?.name,
            userWaitlistPosition = if (signUp?.status == SignUpStatus.WAITLISTED) {
                hike.getWaitlistPosition(signUp.id)
            } else {
                null
            },
        )
    }
}
