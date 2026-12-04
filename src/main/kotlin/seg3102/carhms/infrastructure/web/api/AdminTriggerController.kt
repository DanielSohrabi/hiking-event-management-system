package seg3102.carhms.infrastructure.web.api

import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import seg3102.carhms.application.services.HikeTriggerResult
import seg3102.carhms.application.services.HikeTriggerService

@RestController
@RequestMapping("/api/admin/triggers")
class AdminTriggerController(
    private val hikeTriggerService: HikeTriggerService
) {

    @PostMapping("/close-hikes")
    fun closeHikes(): HikeTriggerResult = hikeTriggerService.closeHikesNow()

    @PostMapping("/send-reminders")
    fun sendReminders(): HikeTriggerResult = hikeTriggerService.sendRemindersNow()
}
