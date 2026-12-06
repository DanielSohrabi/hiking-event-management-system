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
import seg3102.carhms.domain.hikemanagement.events.SignUpPromoted
import seg3102.carhms.domain.hikemanagement.facade.HikeFacade
import seg3102.carhms.domain.hikemanagement.factories.SignUpFactory
import seg3102.carhms.domain.hikemanagement.valueobjects.HikeSchedule
import seg3102.carhms.domain.hikemanagement.valueobjects.MeetingPoint
import seg3102.carhms.domain.notificationsystem.facade.NotificationFacade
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
        val listener = HikeDomainEventListener(
            hikeFacade,
            profileFacade,
            emailService,
            Mockito.mock(NotificationFacade::class.java)
        )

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
        val listener = HikeDomainEventListener(
            hikeFacade,
            profileFacade,
            emailService,
            Mockito.mock(NotificationFacade::class.java)
        )

        listener.onHikeClosed(HikeClosed(UUID.randomUUID(), LocalDateTime.now(), hike.id))

        assertEquals("hiker@example.test", emailService.messages.single().first)
        assertEquals("Registration closed", emailService.messages.single().second.substringBefore('\n'))
    }

    @Test
    fun `queues registration closed emails when the retry queue is available`() {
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
        val emailQueue = Mockito.mock(HikeEmailQueue::class.java)
        val listener = HikeDomainEventListener(
            hikeFacade,
            profileFacade,
            emailService,
            Mockito.mock(NotificationFacade::class.java),
            emailQueue
        )

        listener.onHikeClosed(HikeClosed(UUID.randomUUID(), LocalDateTime.now(), hike.id))

        Mockito.verify(emailQueue).enqueue(
            "hiker@example.test",
            "Registration closed\nRegistration for '${hike.title}' is now closed."
        )
        assertEquals(0, emailService.messages.size)
    }

    @Test
    fun `waitlist promotion event notifies the promoted hiker`() {
        val hike = testHike()
        val hikerId = UUID.randomUUID()
        val email = "promoted@example.test"
        val profileFacade = Mockito.mock(ProfileFacade::class.java)
        Mockito.`when`(profileFacade.getHikerEmailAddress(hikerId)).thenReturn(email)
        val hikeFacade = Mockito.mock(HikeFacade::class.java)
        Mockito.`when`(hikeFacade.getHike(hike.id)).thenReturn(hike)
        val notificationFacade = Mockito.mock(NotificationFacade::class.java)
        val listener = HikeDomainEventListener(
            hikeFacade,
            profileFacade,
            EmailServiceStub(),
            notificationFacade
        )
        val event = SignUpPromoted(
            UUID.randomUUID(),
            LocalDateTime.now(),
            hike.id,
            UUID.randomUUID(),
            hikerId
        )

        listener.onSignUpPromoted(event)

        Mockito.verify(notificationFacade).waitListPromotion(hikerId, email, hike.id)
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
