package seg3102.carhms.infrastructure.scheduling

import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import seg3102.carhms.application.services.HikeTriggerService

@Component
class HikeAutomationScheduler(
    private val hikeTriggerService: HikeTriggerService
) {

    @Scheduled(
        cron = "\${app.hikes.close-scheduler-cron:0 */15 * * * *}",
        zone = "\${app.scheduler.time-zone:America/Toronto}"
    )
    fun closeEligibleHikes() {
        logFailures("Close hikes", hikeTriggerService.closeEligibleHikes().failedHikeIds)
    }

    @Scheduled(cron = "\${app.hikes.reminder-scheduler-cron:0 0 9 * * *}", zone = "\${app.scheduler.time-zone:America/Toronto}")
    fun sendNextDayReminders() {
        logFailures("Send hike reminders", hikeTriggerService.sendNextDayReminders().failedHikeIds)
    }

    private fun logFailures(operation: String, failedHikeIds: List<java.util.UUID>) {
        if (failedHikeIds.isNotEmpty()) {
            logger.error("{} failed for hikes: {}", operation, failedHikeIds)
        }
    }

    private companion object {
        val logger = LoggerFactory.getLogger(HikeAutomationScheduler::class.java)
    }
}
