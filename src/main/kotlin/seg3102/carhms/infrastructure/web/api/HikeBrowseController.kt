package seg3102.carhms.infrastructure.web.api

import org.springframework.http.HttpStatus
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController
import seg3102.carhms.application.dtos.queries.HikeQueryDto
import seg3102.carhms.application.usecases.BrowseHikes
import seg3102.carhms.domain.hikemanagement.entities.Hike
import seg3102.carhms.domain.trail.facade.TrailFacade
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
)

@RestController
class HikeBrowseController(
    private val browseHikes: BrowseHikes,
    private val trailFacade: TrailFacade,
    private val currentUser: CurrentUser,
) {
    @GetMapping("/api/hikes")
    @Transactional(readOnly = true)
    fun browse(): List<HikeBrowseResponse> =
        browseHikes.browseHikes(currentUser.optionalId(), HikeQueryDto())
            .orEmpty()
            .map(::toResponse)

    @GetMapping("/api/hikes/{hikeId}")
    @Transactional(readOnly = true)
    fun details(@PathVariable hikeId: UUID): HikeBrowseResponse =
        browseHikes.browseHikes(currentUser.optionalId(), HikeQueryDto())
            .orEmpty()
            .firstOrNull { it.id == hikeId }
            ?.let(::toResponse)
            ?: throw ApiException(HttpStatus.NOT_FOUND, "HIKE_NOT_FOUND", "This hike is not available for sign-up")

    private fun toResponse(hike: Hike) = HikeBrowseResponse(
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
    )
}
