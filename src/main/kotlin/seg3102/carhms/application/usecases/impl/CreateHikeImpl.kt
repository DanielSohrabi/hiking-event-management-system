package seg3102.carhms.application.usecases.impl

import seg3102.carhms.application.dtos.queries.HikeCreateDto
import seg3102.carhms.application.services.CachedTrailService
import seg3102.carhms.application.services.HikeAccessService
import seg3102.carhms.application.usecases.CreateHike
import seg3102.carhms.domain.hikemanagement.facade.HikeFacade
import seg3102.carhms.domain.hikemanagement.valueobjects.*
import java.time.Clock
import java.time.LocalDateTime
import java.time.Month
import java.util.Locale
import java.util.UUID

class CreateHikeImpl(private val hikes: HikeFacade, private val access: HikeAccessService,
                     private val trails: CachedTrailService, private val clock: Clock) : CreateHike {
    override fun createHike(organizerId: UUID, hikeInfo: HikeCreateDto): UUID {
        access.requireSignedIn(organizerId)
        val qualification = access.organizerQualification(organizerId)
            ?: throw IllegalStateException("Approved organizer required")
        val trail = trails.findById(hikeInfo.trailId) ?: throw IllegalArgumentException("Sufficient cached trail data is unavailable")
        require(trail.hikingPermitted) { "Hiking is not permitted" }
        fun month(value: String): Int = value.toIntOrNull()?.also { require(it in 1..12) }
            ?: Month.valueOf(value.uppercase(Locale.ROOT)).value
        val first = month(trail.openSeason.startMonth)
        val last = month(trail.openSeason.endMonth)
        val selected = hikeInfo.startDate.monthValue
        require(if (first <= last) selected in first..last else selected >= first || selected <= last) { "Outside trail season" }
        require(hikeInfo.startDate >= qualification.issueDate && hikeInfo.startDate <= qualification.expiryDate) { "Certification is not valid on hike date" }
        require(qualification.level.ordinal >= trail.difficulty.ordinal) { "Organizer level is too low" }
        require((hikeInfo.meetingLatitude == null) == (hikeInfo.meetingLongitude == null)) {
            "Both meeting point coordinates must be provided together"
        }
        val schedule = HikeSchedule(hikeInfo.startDate.atTime(hikeInfo.startTime), hikeInfo.expectedDuration, hikeInfo.registrationDeadline)
        return hikes.create(HikeSpecification(organizerId, trail.id, hikeInfo.title, hikeInfo.description,
            schedule, hikeInfo.capacity, trail.difficulty.name,
            MeetingPoint(
                hikeInfo.meetingLatitude ?: trail.trailRoute.startingLatitude,
                hikeInfo.meetingLongitude ?: trail.trailRoute.startingLongitude,
            )), LocalDateTime.now(clock))
    }
}
