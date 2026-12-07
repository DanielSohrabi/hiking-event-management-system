package seg3102.carhms.application.usecases.impl

import org.junit.jupiter.api.Test
import org.mockito.Mockito
import seg3102.carhms.application.dtos.queries.HikeQueryDto
import seg3102.carhms.application.dtos.queries.HikeResultDto
import seg3102.carhms.application.dtos.queries.LatLngDto
import seg3102.carhms.application.services.TrailMapService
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
    private val start = LocalDateTime.of(2027, 5, 10, 9, 30)
    private val deadline = LocalDateTime.of(2027, 5, 9, 18, 0)

    @Test
    fun `maps each hike to a flat result with looked up trail and organizer names`() {
        val query = HikeQueryDto()
        val hikeId = UUID.randomUUID()
        val trailId = UUID.randomUUID()
        val organizerAccountId = UUID.randomUUID()
        val organizerHikerId = UUID.randomUUID()
        val hike = createHike(
            hikeId,
            trailId,
            organizerAccountId,
            mutableListOf(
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
        val trailMapService = Mockito.mock(TrailMapService::class.java)
        Mockito.`when`(trailMapService.routePoints(trailId)).thenReturn(
            listOf(LatLngDto(45.4, -75.7), LatLngDto(45.401, -75.701)),
        )

        val results = BrowseHikesImpl(profileFacade, hikeFacade, trailFacade, trailMapService)
            .browseHikes(organizerAccountId, query)

        assertEquals(
            listOf(
                HikeResultDto(
                    id = hikeId,
                    title = "Morning hike",
                    description = "A relaxed morning hike.",
                    trailName = "Pine Trail",
                    difficulty = "EASY",
                    meetingPointName = "Pine Trail trailhead (approximate)",
                    startDateTime = start,
                    durationMinutes = 95,
                    registrationDeadline = deadline,
                    organizerName = "Rae Hiker",
                    status = "OPEN",
                    capacity = 12,
                    remainingSpots = 12,
                    isOrganizer = true,
                    isParticipating = true,
                    userSignUpStatus = "WAITLISTED",
                    userWaitlistPosition = 1,
                    routePoints = listOf(LatLngDto(45.4, -75.7), LatLngDto(45.401, -75.701)),
                    meetingLatitude = 45.4,
                    meetingLongitude = -75.7,
                ),
            ),
            results,
        )
    }

    @Test
    fun `uses fallback names when a trail or organizer profile is missing`() {
        val query = HikeQueryDto()
        val hikeId = UUID.randomUUID()
        val trailId = UUID.randomUUID()
        val hike = createHike(hikeId, trailId, UUID.randomUUID())
        val profileFacade = Mockito.mock(ProfileFacade::class.java)
        val hikeFacade = Mockito.mock(HikeFacade::class.java)
        Mockito.`when`(hikeFacade.queryHike(query, null)).thenReturn(listOf(hike))
        val trailFacade = Mockito.mock(TrailFacade::class.java)
        val trailMapService = Mockito.mock(TrailMapService::class.java)

        val result = BrowseHikesImpl(profileFacade, hikeFacade, trailFacade, trailMapService)
            .browseHikes(null, query).single()

        assertEquals("Unknown trail", result.trailName)
        assertEquals("Unknown organizer", result.organizerName)
        assertEquals("Unknown meeting point (approximate)", result.meetingPointName)
        assertEquals(false, result.isOrganizer)
        assertEquals(false, result.isParticipating)
    }

    @Test
    fun `returns an empty list when the hike facade has no result`() {
        val query = HikeQueryDto()
        val profileFacade = Mockito.mock(ProfileFacade::class.java)
        val hikeFacade = Mockito.mock(HikeFacade::class.java)
        Mockito.`when`(hikeFacade.queryHike(query, null)).thenReturn(null)
        val trailFacade = Mockito.mock(TrailFacade::class.java)
        val trailMapService = Mockito.mock(TrailMapService::class.java)

        val results = BrowseHikesImpl(profileFacade, hikeFacade, trailFacade, trailMapService)
            .browseHikes(null, query)

        assertEquals(emptyList(), results)
    }

    @Test
    fun `reports the viewer's own sign-up status and waitlist position`() {
        val query = HikeQueryDto()
        val trailId = UUID.randomUUID()
        val viewerAccountId = UUID.randomUUID()
        val viewerHikerId = UUID.randomUUID()
        val otherHikerId = UUID.randomUUID()
        val waitlistedHike = createHike(
            UUID.randomUUID(), trailId, UUID.randomUUID(),
            mutableListOf(
                SignUp(UUID.randomUUID(), otherHikerId, start.minusDays(3), SignUpStatus.WAITLISTED),
                SignUp(UUID.randomUUID(), viewerHikerId, start.minusDays(2), SignUpStatus.WAITLISTED),
            ),
        )
        val confirmedHike = createHike(
            UUID.randomUUID(), trailId, UUID.randomUUID(),
            mutableListOf(SignUp(UUID.randomUUID(), viewerHikerId, start.minusDays(2), SignUpStatus.CONFIRMED)),
        )
        val cancelledHike = createHike(
            UUID.randomUUID(), trailId, UUID.randomUUID(),
            mutableListOf(SignUp(UUID.randomUUID(), viewerHikerId, start.minusDays(2), SignUpStatus.CANCELLED)),
        )
        val untouchedHike = createHike(UUID.randomUUID(), trailId, UUID.randomUUID())
        val viewer = Mockito.mock(Hiker::class.java)
        Mockito.`when`(viewer.id).thenReturn(viewerHikerId)
        val profileFacade = Mockito.mock(ProfileFacade::class.java)
        Mockito.`when`(profileFacade.getHikerByUserAccountId(viewerAccountId)).thenReturn(viewer)
        val hikeFacade = Mockito.mock(HikeFacade::class.java)
        Mockito.`when`(hikeFacade.queryHike(query, null))
            .thenReturn(listOf(waitlistedHike, confirmedHike, cancelledHike, untouchedHike))
        val trailFacade = Mockito.mock(TrailFacade::class.java)
        val trailMapService = Mockito.mock(TrailMapService::class.java)

        val results = BrowseHikesImpl(profileFacade, hikeFacade, trailFacade, trailMapService)
            .browseHikes(viewerAccountId, query)

        assertEquals(listOf("WAITLISTED", "CONFIRMED", null, null), results.map { it.userSignUpStatus })
        assertEquals(listOf(2, null, null, null), results.map { it.userWaitlistPosition })
        assertEquals(listOf(true, true, false, false), results.map { it.isParticipating })
    }

    private fun createHike(
        id: UUID,
        trailId: UUID,
        organizerAccountId: UUID,
        signUps: MutableList<SignUp> = mutableListOf(),
    ) = Hike(
        id = id,
        creatorId = organizerAccountId,
        trailId = trailId,
        title = "Morning hike",
        description = "A relaxed morning hike.",
        capacity = 12,
        difficulty = "EASY",
        schedule = HikeSchedule(start, Duration.ofMinutes(95), deadline),
        meetingPoint = MeetingPoint(45.4, -75.7),
        status = HikeStatus.OPEN,
        signUps = signUps,
    )
}
