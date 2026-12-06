package seg3102.carhms.application.services

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import seg3102.carhms.application.usecases.CloseHike
import seg3102.carhms.application.usecases.SendHikeReminder
import seg3102.carhms.domain.hikemanagement.entities.Hike
import seg3102.carhms.domain.hikemanagement.entities.HikeStatus
import seg3102.carhms.domain.hikemanagement.entities.SignUp
import seg3102.carhms.domain.hikemanagement.entities.SignUpStatus
import seg3102.carhms.domain.hikemanagement.facade.HikeFacade
import seg3102.carhms.domain.hikemanagement.valueobjects.HikeSchedule
import seg3102.carhms.domain.hikemanagement.valueobjects.MeetingPoint
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.UUID

class HikeTriggerServiceTest {
    private val clock = Clock.fixed(
        Instant.parse("2026-08-01T14:00:00Z"),
        ZoneId.of("America/Toronto")
    )

    @Test
    fun `closes only open or full hikes whose registration deadline has passed`() {
        val now = LocalDateTime.now(clock)
        val due = hike(registrationDeadline = now.minusMinutes(1), status = HikeStatus.OPEN)
        val full = hike(registrationDeadline = now.minusMinutes(1), status = HikeStatus.FULL)
        val notDue = hike(registrationDeadline = now.plusMinutes(1), status = HikeStatus.OPEN)
        val alreadyClosed = hike(registrationDeadline = now.minusMinutes(1), status = HikeStatus.CLOSED)
        val facade = facadeWith(listOf(due, full, notDue, alreadyClosed))
        val closedIds = mutableListOf<UUID>()
        val closedActorIds = mutableListOf<UUID?>()
        val closeHike = object : CloseHike {
            override fun closeHike(hikeId: UUID, actorId: UUID?): Boolean {
                closedIds.add(hikeId)
                closedActorIds.add(actorId)
                return true
            }
        }
        val service = HikeTriggerService(facade, closeHike, reminderStub(), clock)

        val result = service.closeEligibleHikes()

        assertEquals(2, result.selected)
        assertEquals(listOf(due.id, full.id), closedIds)
        assertEquals(listOf(null, null), closedActorIds)
    }

    @Test
    fun `sends reminders only for hikes starting tomorrow`() {
        val tomorrow = LocalDateTime.now(clock).plusDays(1)
        val due = hike(startDate = tomorrow, hasConfirmedSignUp = true)
        val closed = hike(startDate = tomorrow, status = HikeStatus.CLOSED, hasConfirmedSignUp = true)
        val cancelled = hike(startDate = tomorrow, status = HikeStatus.CANCELLED, hasConfirmedSignUp = true)
        val later = hike(startDate = tomorrow.plusDays(1), hasConfirmedSignUp = true)
        val noParticipants = hike(startDate = tomorrow)
        val facade = facadeWith(listOf(due, closed, cancelled, later, noParticipants))
        val remindedIds = mutableListOf<UUID>()
        val sendReminder = object : SendHikeReminder {
            override fun sendHikeReminder(hikeId: UUID): Boolean {
                remindedIds.add(hikeId)
                return true
            }
        }
        val service = HikeTriggerService(facade, closeStub(), sendReminder, clock)

        val result = service.sendNextDayReminders()

        assertEquals(2, result.selected)
        assertEquals(listOf(due.id, closed.id), remindedIds)
    }

    @Test
    fun `manual triggers include future hikes without waiting for their deadlines`() {
        val now = LocalDateTime.now(clock)
        val future = hike(
            startDate = now.plusDays(5),
            registrationDeadline = now.plusDays(2),
            hasConfirmedSignUp = true
        )
        val noParticipants = hike(startDate = now.plusDays(3))
        val past = hike(startDate = now.minusDays(1), registrationDeadline = now.minusDays(2))
        val facade = facadeWith(listOf(future, noParticipants, past))
        val closedIds = mutableListOf<UUID>()
        val closedActorIds = mutableListOf<UUID?>()
        val remindedIds = mutableListOf<UUID>()
        val closeHike = object : CloseHike {
            override fun closeHike(hikeId: UUID, actorId: UUID?): Boolean {
                closedIds.add(hikeId)
                closedActorIds.add(actorId)
                return true
            }
        }
        val sendReminder = object : SendHikeReminder {
            override fun sendHikeReminder(hikeId: UUID): Boolean {
                remindedIds.add(hikeId)
                return true
            }
        }
        val service = HikeTriggerService(facade, closeHike, sendReminder, clock)
        val actorId = UUID.randomUUID()

        assertEquals(2, service.closeHikesNow(actorId).succeeded)
        assertEquals(1, service.sendRemindersNow().succeeded)
        assertEquals(listOf(future.id, noParticipants.id), closedIds)
        assertEquals(listOf(actorId, actorId), closedActorIds)
        assertEquals(listOf(future.id), remindedIds)
    }

    @Test
    fun `does not select next-day hikes without confirmed participants`() {
        val noParticipants = hike(startDate = LocalDateTime.now(clock).plusDays(1))
        val service = HikeTriggerService(
            facadeWith(listOf(noParticipants)),
            closeStub(),
            reminderStub(),
            clock
        )

        val result = service.sendNextDayReminders()

        assertEquals(0, result.selected)
        assertEquals(0, result.succeeded)
    }

    @Test
    fun `individual triggers run only for the requested eligible hike`() {
        val closeTarget = hike(startDate = LocalDateTime.now(clock).plusDays(2))
        val reminderTarget = hike(
            startDate = LocalDateTime.now(clock).plusDays(3),
            hasConfirmedSignUp = true
        )
        val closedIds = mutableListOf<UUID>()
        val remindedIds = mutableListOf<UUID>()
        val closeHike = object : CloseHike {
            override fun closeHike(hikeId: UUID, actorId: UUID?): Boolean {
                closedIds.add(hikeId)
                return true
            }
        }
        val sendReminder = object : SendHikeReminder {
            override fun sendHikeReminder(hikeId: UUID): Boolean {
                remindedIds.add(hikeId)
                return true
            }
        }
        val service = HikeTriggerService(
            facadeWith(listOf(closeTarget, reminderTarget)),
            closeHike,
            sendReminder,
            clock
        )

        assertEquals(1, service.closeHikeNow(closeTarget.id).succeeded)
        assertEquals(1, service.sendReminderNow(reminderTarget.id).succeeded)
        assertEquals(0, service.sendReminderNow(closeTarget.id).selected)
        assertEquals(listOf(closeTarget.id), closedIds)
        assertEquals(listOf(reminderTarget.id), remindedIds)
    }

    @Test
    fun `continues processing hikes after one trigger throws`() {
        val now = LocalDateTime.now(clock)
        val fails = hike(registrationDeadline = now.minusMinutes(2))
        val succeeds = hike(registrationDeadline = now.minusMinutes(1))
        val attemptedIds = mutableListOf<UUID>()
        val closeHike = object : CloseHike {
            override fun closeHike(hikeId: UUID, actorId: UUID?): Boolean {
                attemptedIds.add(hikeId)
                if (hikeId == fails.id) throw IllegalStateException("trigger failed")
                return true
            }
        }
        val service = HikeTriggerService(
            facadeWith(listOf(fails, succeeds)),
            closeHike,
            reminderStub(),
            clock
        )

        val result = service.closeEligibleHikes()

        assertEquals(2, result.selected)
        assertEquals(1, result.succeeded)
        assertEquals(listOf(fails.id), result.failedHikeIds)
        assertEquals(listOf(fails.id, succeeds.id), attemptedIds)
    }

    private fun facadeWith(hikes: List<Hike>): HikeFacade = object : HikeFacade by unsupportedHikeFacade() {
        override fun getAllHikes(): List<Hike> = hikes
        override fun getHike(hikeId: UUID): Hike? = hikes.find { it.id == hikeId }
    }

    private fun unsupportedHikeFacade(): HikeFacade =
        org.mockito.Mockito.mock(HikeFacade::class.java)

    private fun hike(
        startDate: LocalDateTime = LocalDateTime.now(clock).plusDays(1),
        registrationDeadline: LocalDateTime = LocalDateTime.now(clock).minusDays(1),
        status: HikeStatus = HikeStatus.OPEN,
        hasConfirmedSignUp: Boolean = false
    ) = Hike(
        id = UUID.randomUUID(),
        creatorId = UUID.randomUUID(),
        trailId = UUID.randomUUID(),
        title = "Test hike",
        description = "Test",
        capacity = 4,
        difficulty = "EASY",
        schedule = HikeSchedule(startDate, Duration.ofHours(2), registrationDeadline),
        meetingPoint = MeetingPoint(45.4, -75.5),
        status = status,
        signUps = if (hasConfirmedSignUp) mutableListOf(
            SignUp(UUID.randomUUID(), UUID.randomUUID(), LocalDateTime.now(clock), SignUpStatus.CONFIRMED)
        ) else mutableListOf()
    )

    private fun closeStub() = object : CloseHike {
        override fun closeHike(hikeId: UUID, actorId: UUID?) = true
    }

    private fun reminderStub() = object : SendHikeReminder {
        override fun sendHikeReminder(hikeId: UUID) = true
    }
}
