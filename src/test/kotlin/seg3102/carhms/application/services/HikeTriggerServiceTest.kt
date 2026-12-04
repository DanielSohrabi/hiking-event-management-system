package seg3102.carhms.application.services

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import seg3102.carhms.application.usecases.CloseHike
import seg3102.carhms.application.usecases.SendHikeReminder
import seg3102.carhms.domain.hikemanagement.entities.Hike
import seg3102.carhms.domain.hikemanagement.entities.HikeStatus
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
        val closeHike = object : CloseHike {
            override fun closeHike(hikeId: UUID): Boolean {
                closedIds.add(hikeId)
                return true
            }
        }
        val service = HikeTriggerService(facade, closeHike, reminderStub(), clock)

        val result = service.closeEligibleHikes()

        assertEquals(2, result.selected)
        assertEquals(listOf(due.id, full.id), closedIds)
    }

    @Test
    fun `sends reminders only for hikes starting tomorrow`() {
        val tomorrow = LocalDateTime.now(clock).plusDays(1)
        val due = hike(startDate = tomorrow)
        val closed = hike(startDate = tomorrow, status = HikeStatus.CLOSED)
        val cancelled = hike(startDate = tomorrow, status = HikeStatus.CANCELLED)
        val later = hike(startDate = tomorrow.plusDays(1))
        val facade = facadeWith(listOf(due, closed, cancelled, later))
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
        val future = hike(startDate = now.plusDays(5), registrationDeadline = now.plusDays(2))
        val past = hike(startDate = now.minusDays(1), registrationDeadline = now.minusDays(2))
        val facade = facadeWith(listOf(future, past))
        val closedIds = mutableListOf<UUID>()
        val remindedIds = mutableListOf<UUID>()
        val closeHike = object : CloseHike {
            override fun closeHike(hikeId: UUID): Boolean {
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
        val service = HikeTriggerService(facade, closeHike, sendReminder, clock)

        assertEquals(1, service.closeHikesNow().succeeded)
        assertEquals(1, service.sendRemindersNow().succeeded)
        assertEquals(listOf(future.id), closedIds)
        assertEquals(listOf(future.id), remindedIds)
    }

    private fun facadeWith(hikes: List<Hike>): HikeFacade = object : HikeFacade by unsupportedHikeFacade() {
        override fun getAllHikes(): List<Hike> = hikes
    }

    private fun unsupportedHikeFacade(): HikeFacade =
        org.mockito.Mockito.mock(HikeFacade::class.java)

    private fun hike(
        startDate: LocalDateTime = LocalDateTime.now(clock).plusDays(1),
        registrationDeadline: LocalDateTime = LocalDateTime.now(clock).minusDays(1),
        status: HikeStatus = HikeStatus.OPEN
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
        status = status
    )

    private fun closeStub() = object : CloseHike {
        override fun closeHike(hikeId: UUID) = true
    }

    private fun reminderStub() = object : SendHikeReminder {
        override fun sendHikeReminder(hikeId: UUID) = true
    }
}
