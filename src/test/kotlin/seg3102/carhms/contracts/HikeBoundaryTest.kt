package seg3102.carhms.contracts

import seg3102.carhms.contracts.testStubs.HikeFixture

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import seg3102.carhms.domain.hikemanagement.entities.*
import seg3102.carhms.domain.hikemanagement.events.HikeClosed
import seg3102.carhms.domain.hikemanagement.valueobjects.*
import seg3102.carhms.application.dtos.queries.OrganizerLevel
import seg3102.carhms.domain.trail.valueobjects.Season
import seg3102.carhms.domain.trail.entities.DifficultyLevel
import seg3102.carhms.domain.trail.valueobjects.OpenSeason
import java.time.Duration
import java.util.UUID

class HikeBoundaryTest {
    @Test fun `invalid create inputs leave no state or events`() {
        val cases: List<(HikeFixture) -> Unit> = listOf(
            { it.info = it.info.copy(capacity = 0) },
            { it.info = it.info.copy(description = " ") },
            { it.info = it.info.copy(expectedDuration = Duration.ZERO) },
            { it.info = it.info.copy(registrationDeadline = it.info.startDate.atTime(it.info.startTime)) },
            { it.info = it.info.copy(registrationDeadline = it.info.startDate.atTime(it.info.startTime).minusWeeks(2).minusSeconds(1)) },
            { it.trail!!.hikingPermitted = false },
            { it.trail!!.openSeason = OpenSeason(Season.SUMMER, "June", "August") },
            { it.qualification = it.qualification!!.copy(level = OrganizerLevel.EASY) },
            { it.qualification = it.qualification!!.copy(issueDate = it.info.startDate.plusDays(1)) },
            { it.qualification = null }, { it.trail = null }, { it.signedIn = false },
            { it.info = it.info.copy(registrationDeadline = it.now) }
        )
        cases.forEachIndexed { index, change ->
            val f = HikeFixture(); change(f); f.invokeCreate()
            assertNotNull(f.error, "Case $index"); assertTrue(f.stored.isEmpty()); assertTrue(f.emitted.isEmpty())
        }
    }
    @Test fun `inclusive certificate expiry and winter season work`() {
        val f = HikeFixture()
        f.trail!!.openSeason = OpenSeason(Season.WINTER, "November", "March")
        f.qualification = f.qualification!!.copy(expiryDate = f.info.startDate, level = OrganizerLevel.MODERATE)
        f.invokeCreate(); assertNull(f.error)
        f.trail!!.difficulty = DifficultyLevel.DIFFICULT
        assertEquals("MODERATE", f.stored.getValue(f.createdId!!).difficulty)
        val first = f.createdId
        f.trail!!.difficulty = DifficultyLevel.MODERATE
        f.invokeCreate(); assertNull(f.error); assertNotEquals(first, f.createdId)
    }
    @Test fun `blank reason and duplicate cancellation do not mutate twice`() {
        val f = HikeFixture(); f.existing(); f.reason = " "
        f.invokeCancel(); assertNotNull(f.error); assertEquals(HikeStatus.FULL, f.hike.status); assertTrue(f.emitted.isEmpty())
        f.reason = "Storm"; f.error = null; f.invokeCancel(); assertNull(f.error)
        val count = f.emitted.size; f.invokeCancel(); assertNotNull(f.error)
        assertEquals(count, f.emitted.size); assertEquals(2, f.sent.size)
    }
    @Test fun `cancellation at start instant is rejected`() {
        val f = HikeFixture(); f.existing()
        assertThrows(IllegalArgumentException::class.java) { f.hike.cancel(f.actor, "Storm", f.hike.schedule.startDate) }
        assertEquals(HikeStatus.FULL, f.hike.status)
    }

    @Test fun `closing a hike records the actor and rejects cancelled hikes`() {
        val f = HikeFixture()
        val hike = f.existing()
        val actorId = UUID.randomUUID()

        assertTrue(f.facade.closeHike(hike.id, actorId))
        assertEquals(actorId, f.emitter.events.filterIsInstance<HikeClosed>().single().actorId)

        hike.status = HikeStatus.CANCELLED
        assertThrows(IllegalArgumentException::class.java) { hike.closeHike() }
        assertEquals(HikeStatus.CANCELLED, hike.status)
    }
}
