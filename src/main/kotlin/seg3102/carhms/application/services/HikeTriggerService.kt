package seg3102.carhms.application.services

import org.springframework.stereotype.Service
import seg3102.carhms.application.usecases.CloseHike
import seg3102.carhms.application.usecases.SendHikeReminder
import seg3102.carhms.domain.hikemanagement.entities.HikeStatus
import seg3102.carhms.domain.hikemanagement.facade.HikeFacade
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

data class HikeTriggerResult(
    val selected: Int,
    val succeeded: Int,
    val failedHikeIds: List<UUID>
)

@Service
class HikeTriggerService(
    private val hikeFacade: HikeFacade,
    private val closeHike: CloseHike,
    private val sendHikeReminder: SendHikeReminder,
    private val clock: Clock
) {

    fun closeEligibleHikes(): HikeTriggerResult {
        val now = LocalDateTime.now(clock)
        val eligibleHikes = hikeFacade.getAllHikes().filter {
            it.status in setOf(HikeStatus.OPEN, HikeStatus.FULL) &&
                it.schedule.registrationDeadline <= now
        }
        return runFor(eligibleHikes.map { it.id }, closeHike::closeHike)
    }

    fun closeHikesNow(): HikeTriggerResult {
        val now = LocalDateTime.now(clock)
        val eligibleHikes = hikeFacade.getAllHikes().filter {
            (it.status == HikeStatus.OPEN || it.status == HikeStatus.FULL) &&
                it.schedule.startDate.isAfter(now)
        }
        return runFor(eligibleHikes.map { it.id }, closeHike::closeHike)
    }

    fun sendNextDayReminders(): HikeTriggerResult {
        val tomorrow = LocalDate.now(clock).plusDays(1)
        val eligibleHikes = hikeFacade.getAllHikes().filter {
            it.status != HikeStatus.CANCELLED && it.schedule.startDate.toLocalDate() == tomorrow
        }
        return runFor(eligibleHikes.map { it.id }, sendHikeReminder::sendHikeReminder)
    }

    fun sendRemindersNow(): HikeTriggerResult {
        val now = LocalDateTime.now(clock)
        val eligibleHikes = hikeFacade.getAllHikes().filter {
            it.status != HikeStatus.CANCELLED && it.schedule.startDate.isAfter(now)
        }
        return runFor(eligibleHikes.map { it.id }, sendHikeReminder::sendHikeReminder)
    }

    private fun runFor(hikeIds: List<UUID>, action: (UUID) -> Boolean): HikeTriggerResult {
        val failures = hikeIds.filterNot(action)
        return HikeTriggerResult(
            selected = hikeIds.size,
            succeeded = hikeIds.size - failures.size,
            failedHikeIds = failures
        )
    }
}
