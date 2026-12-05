package seg3102.carhms.application.usecases.impl

import org.junit.jupiter.api.Test
import org.mockito.Mockito
import seg3102.carhms.application.dtos.queries.HikeQueryDto
import seg3102.carhms.application.dtos.queries.HikeResultDto
import seg3102.carhms.domain.hikemanagement.entities.Hike
import seg3102.carhms.domain.hikemanagement.entities.HikeStatus
import seg3102.carhms.domain.hikemanagement.entities.SignUp
import seg3102.carhms.domain.hikemanagement.entities.SignUpStatus
import seg3102.carhms.domain.hikemanagement.facade.HikeFacade
import seg3102.carhms.domain.hikemanagement.valueobjects.HikeSchedule
import seg3102.carhms.domain.hikemanagement.valueobjects.MeetingPoint
import seg3102.carhms.domain.profilemanagement.entities.Hiker
import seg3102.carhms.domain.profilemanagement.facade.ProfileFacade
import seg3102.carhms.domain.trail.entities.Trail
import seg3102.carhms.domain.trail.facade.TrailFacade
import java.time.Duration
import java.time.LocalDateTime
import java.util.UUID
import kotlin.test.assertEquals

class BrowseHikesImplTest {
    @Test
    fun `maps each hike to a flat result with looked up trail and organizer names`() {
        val query = HikeQueryDto()
        val hikeId = UUID.randomUUID()
        val trailId = UUID.randomUUID()
        val organizerAccountId = UUID.randomUUID()
        val organizerHikerId = UUID.randomUUID()
        val start = LocalDateTime.of(2027, 5, 10, 9, 30)
        val deadline = LocalDateTime.of(2027, 5, 9, 18, 0)
        val hike = Hike(
            id = hikeId,
            creatorId = organizerAccountId,
            trailId = trailId,
            title = "Morning hike",
            description = "A relaxed morning hike.",
            capacity = 12,
            difficulty = "EASY",
            schedule = HikeSchedule(start, Duration.ofMinutes(95), deadline),
            meetingPoint = MeetingPoint(45.4, -75.7),
            status = HikeStatus.OPEN,
            signUps = mutableListOf(
                SignUp(UUID.randomUUID(), organizerHikerId, start.minusDays(1), SignUpStatus.WAITLISTED),
            ),
        )
        val trail = Mockito.mock(Trail::class.java)
        Mockito.`when`(trail.name).thenReturn("Pine Trail")
        val organizer = Mockito.mock(Hiker::class.java)
        Mockito.`when`(organizer.id).thenReturn(organizerHikerId)
        Mockito.`when`(organizer.firstName).thenReturn("Rae")
        Mockito.`when`(organizer.lastName).thenReturn("Hiker")
        val profileFacade = Mockito.mock(ProfileFacade::class.java)
        Mockito.`when`(profileFacade.getHikerByUserAccountId(organizerAccountId)).thenReturn(organizer)
        val hikeFacade = Mockito.mock(HikeFacade::class.java)
        Mockito.`when`(hikeFacade.queryHike(query, null)).thenReturn(listOf(hike))
        val trailFacade = Mockito.mock(TrailFacade::class.java)
        Mockito.`when`(trailFacade.getTrail(trailId)).thenReturn(trail)

        val results = BrowseHikesImpl(profileFacade, hikeFacade, trailFacade).browseHikes(organizerHikerId, query)

        assertEquals(
            listOf(
                HikeResultDto(
                    id = hikeId,
                    title = "Morning hike",
                    description = "A relaxed morning hike.",
                    trailName = "Pine Trail",
                    difficulty = "EASY",
                    meetingPointName = "Pine Trail trailhead",
                    startDateTime = start,
                    durationMinutes = 95,
                    registrationDeadline = deadline,
                    organizerName = "Rae Hiker",
                    status = "OPEN",
                    capacity = 12,
                    remainingSpots = 12,
                    isOrganizer = true,
                    isParticipating = true,
                ),
            ),
            results,
        )
    }
}
