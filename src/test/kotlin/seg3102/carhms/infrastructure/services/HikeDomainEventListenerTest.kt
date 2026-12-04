package seg3102.carhms.infrastructure.services

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import seg3102.carhms.contracts.testStubs.services.EmailServiceStub
import seg3102.carhms.domain.hikemanagement.entities.Hike
import seg3102.carhms.domain.hikemanagement.entities.SignUp
import seg3102.carhms.domain.hikemanagement.entities.SignUpStatus
import seg3102.carhms.domain.hikemanagement.events.HikeClosed
import seg3102.carhms.domain.hikemanagement.events.HikeEvent
import seg3102.carhms.domain.hikemanagement.facade.HikeFacade
import seg3102.carhms.domain.hikemanagement.factories.SignUpFactory
import seg3102.carhms.domain.hikemanagement.valueobjects.HikeSchedule
import seg3102.carhms.domain.hikemanagement.valueobjects.MeetingPoint
import seg3102.carhms.domain.profilemanagement.facade.ProfileFacade
import java.time.Duration
import java.time.LocalDateTime
import java.util.UUID

class HikeDomainEventListenerTest {

    @Test
    fun `notifies hike creator when hike is created`() {
        val hike = testHike()
        val profileFacade = Mockito.mock(ProfileFacade::class.java)
        Mockito.`when`(profileFacade.getHikerEmailAddress(hike.creatorId)).thenReturn("creator@example.test")
        val hikeFacade = Mockito.mock(HikeFacade::class.java)
        Mockito.`when`(hikeFacade.getHike(hike.id)).thenReturn(hike)
        val emailService = EmailServiceStub()
        val listener = HikeDomainEventListener(hikeFacade, profileFacade, emailService)

        listener.onHikeEvent(HikeEvent(hike.id, "HikeCreated", LocalDateTime.now(), hike.creatorId))

        assertEquals("creator@example.test", emailService.messages.single().first)
        assertEquals("Hike created", emailService.messages.single().second.substringBefore('\n'))
    }

    @Test
    fun `notifies confirmed hikers when registration closes`() {
        val hike = testHike()
        val hikerId = UUID.randomUUID()
        hike.addSignUp(
            hikerId,
            object : SignUpFactory {
                override fun create(
                    hikerId: UUID,
                    joinedAt: LocalDateTime,
                    status: SignUpStatus
                ) = SignUp(UUID.randomUUID(), hikerId, joinedAt, status)
            },
            LocalDateTime.now()
        )
        val profileFacade = Mockito.mock(ProfileFacade::class.java)
        Mockito.`when`(profileFacade.getHikerEmailAddress(hikerId)).thenReturn("hiker@example.test")
        val hikeFacade = Mockito.mock(HikeFacade::class.java)
        Mockito.`when`(hikeFacade.getHike(hike.id)).thenReturn(hike)
        val emailService = EmailServiceStub()
        val listener = HikeDomainEventListener(hikeFacade, profileFacade, emailService)

        listener.onHikeClosed(HikeClosed(UUID.randomUUID(), LocalDateTime.now(), hike.id))

        assertEquals("hiker@example.test", emailService.messages.single().first)
        assertEquals("Registration closed", emailService.messages.single().second.substringBefore('\n'))
    }

    private fun testHike() = Hike(
        id = UUID.randomUUID(),
        creatorId = UUID.randomUUID(),
        trailId = UUID.randomUUID(),
        title = "Test hike",
        description = "Test",
        capacity = 4,
        difficulty = "EASY",
        schedule = HikeSchedule(
            LocalDateTime.now().plusDays(2),
            Duration.ofHours(2),
            LocalDateTime.now().plusDays(1)
        ),
        meetingPoint = MeetingPoint(45.4, -75.5)
    )
}
