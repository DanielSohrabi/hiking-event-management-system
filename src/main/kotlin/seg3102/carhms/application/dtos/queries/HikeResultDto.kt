package seg3102.carhms.application.dtos.queries

import com.fasterxml.jackson.annotation.JsonProperty
import java.time.LocalDateTime
import java.util.UUID

data class HikeResultDto(
    val id: UUID,
    val title: String,
    val description: String,
    val trailName: String,
    val difficulty: String,
    val meetingPointName: String,
    val startDateTime: LocalDateTime,
    val durationMinutes: Long,
    val registrationDeadline: LocalDateTime,
    val organizerName: String,
    val status: String,
    val capacity: Int,
    val remainingSpots: Int,
    @get:JsonProperty("isOrganizer")
    val isOrganizer: Boolean,
    @get:JsonProperty("isParticipating")
    val isParticipating: Boolean,
    val userSignUpStatus: String? = null,
    val userWaitlistPosition: Int? = null,
    val routePoints: List<LatLngDto>,
    val meetingLatitude: Double,
    val meetingLongitude: Double,
)
