package seg3102.carhms.application.services

import org.slf4j.LoggerFactory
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
        return runFor(eligibleHikes.map { it.id }) { closeHike.closeHike(it) }
    }

    fun closeHikesNow(actorId: UUID? = null): HikeTriggerResult {
        val now = LocalDateTime.now(clock)
        val eligibleHikes = hikeFacade.getAllHikes().filter {
            (it.status == HikeStatus.OPEN || it.status == HikeStatus.FULL) &&
                it.schedule.startDate.isAfter(now)
        }
        return runFor(eligibleHikes.map { it.id }) { closeHike.closeHike(it, actorId) }
    }

    fun closeHikeNow(hikeId: UUID, actorId: UUID? = null): HikeTriggerResult {
        val now = LocalDateTime.now(clock)
        val hike = hikeFacade.getHike(hikeId)
        val isEligible = hike != null &&
            hike.status in setOf(HikeStatus.OPEN, HikeStatus.FULL) &&
            hike.schedule.startDate.isAfter(now)
        return runFor(if (isEligible) listOf(hikeId) else emptyList()) { closeHike.closeHike(it, actorId) }
    }

    fun sendNextDayReminders(): HikeTriggerResult {
        val tomorrow = LocalDate.now(clock).plusDays(1)
        val eligibleHikes = hikeFacade.getAllHikes().filter {
            it.status != HikeStatus.CANCELLED &&
                it.schedule.startDate.toLocalDate() == tomorrow &&
                it.confirmedSignUps().isNotEmpty()
        }
        return runFor(eligibleHikes.map { it.id }, sendHikeReminder::sendHikeReminder)
    }

    fun sendRemindersNow(): HikeTriggerResult {
        val now = LocalDateTime.now(clock)
        val eligibleHikes = hikeFacade.getAllHikes().filter {
            it.status != HikeStatus.CANCELLED &&
                it.schedule.startDate.isAfter(now) &&
                it.confirmedSignUps().isNotEmpty()
        }
        return runFor(eligibleHikes.map { it.id }, sendHikeReminder::sendHikeReminder)
    }

    fun sendReminderNow(hikeId: UUID): HikeTriggerResult {
        val now = LocalDateTime.now(clock)
        val hike = hikeFacade.getHike(hikeId)
        val isEligible = hike != null &&
            hike.status != HikeStatus.CANCELLED &&
            hike.schedule.startDate.isAfter(now) &&
            hike.confirmedSignUps().isNotEmpty()
        return runFor(if (isEligible) listOf(hikeId) else emptyList(), sendHikeReminder::sendHikeReminder)
    }

    private fun runFor(hikeIds: List<UUID>, action: (UUID) -> Boolean): HikeTriggerResult {
        val failures = hikeIds.filterNot { hikeId ->
            try {
                action(hikeId)
            } catch (exception: Exception) {
                logger.error("Hike trigger failed for {}", hikeId, exception)
                false
            }
        }
        return HikeTriggerResult(
            selected = hikeIds.size,
            succeeded = hikeIds.size - failures.size,
            failedHikeIds = failures
        )
    }

    private companion object {
        val logger = LoggerFactory.getLogger(HikeTriggerService::class.java)
    }
}
