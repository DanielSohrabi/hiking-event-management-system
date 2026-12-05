package seg3102.carhms.infrastructure.web.api

import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import seg3102.carhms.application.services.HikeTriggerResult
import seg3102.carhms.application.services.HikeTriggerService
import java.util.UUID

@RestController
@RequestMapping("/api/admin/triggers")
class AdminTriggerController(
    private val hikeTriggerService: HikeTriggerService
) {

    @PostMapping("/close-hikes")
    fun closeHikes(): HikeTriggerResult = hikeTriggerService.closeHikesNow()

    @PostMapping("/close-hikes/{hikeId}")
    fun closeHike(@PathVariable hikeId: UUID): HikeTriggerResult =
        hikeTriggerService.closeHikeNow(hikeId)

    @PostMapping("/send-reminders")
    fun sendReminders(): HikeTriggerResult = hikeTriggerService.sendRemindersNow()

    @PostMapping("/send-reminders/{hikeId}")
    fun sendReminder(@PathVariable hikeId: UUID): HikeTriggerResult =
        hikeTriggerService.sendReminderNow(hikeId)
}
