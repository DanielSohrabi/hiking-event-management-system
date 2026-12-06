package seg3102.carhms.application.usecases

import seg3102.carhms.application.dtos.queries.LatLngDto
import java.time.LocalDateTime
import java.util.UUID

data class TrailOption(val id: UUID, val name: String, val difficulty: String, val openSeason: String,
                       val latitude: Double, val longitude: Double, val hikingPermitted: Boolean,
                       val routePoints: List<LatLngDto>)
data class ManagedHike(val id: UUID, val title: String, val description: String, val trailName: String,
                       val startDate: LocalDateTime, val registrationDeadline: LocalDateTime,
                       val durationMinutes: Long, val capacity: Int, val remainingSpots: Int,
                       val difficulty: String, val status: String, val latitude: Double, val longitude: Double,
                       val canCancel: Boolean, val cancellationReason: String?,
                       val routePoints: List<LatLngDto>)
data class HikeManagement(val canCreate: Boolean, val administrator: Boolean, val hikes: List<ManagedHike>)
data class SignedUpHike(
    val signUpId: UUID,
    val hikeId: UUID,
    val title: String,
    val trailName: String,
    val startDate: LocalDateTime,
    val latitude: Double,
    val longitude: Double,
    val hikeStatus: String,
    val signUpStatus: String,
    val waitlistPosition: Int?,
    val canCancel: Boolean,
    val routePoints: List<LatLngDto>,
)

interface ManageHikes {
    fun overview(userId: UUID): HikeManagement
    fun trails(userId: UUID): List<TrailOption>
    fun signUps(userId: UUID): List<SignedUpHike>
}
