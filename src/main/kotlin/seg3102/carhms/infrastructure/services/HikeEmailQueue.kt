package seg3102.carhms.infrastructure.services

import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import seg3102.carhms.adapters.services.MailEmailService
import seg3102.carhms.application.services.CancellationNotice
import seg3102.carhms.application.services.EmailService
import seg3102.carhms.application.services.FailedHikeNotificationStore
import seg3102.carhms.application.services.HikeEmailService
import seg3102.carhms.domain.hikemanagement.facade.HikeFacade
import seg3102.carhms.domain.profilemanagement.facade.ProfileFacade
import seg3102.carhms.infrastructure.jpa.entities.PendingEmail
import seg3102.carhms.infrastructure.jpa.dao.PendingEmailRepository
import java.util.UUID

/** Queued in the same transaction as the hike; delivery failures survive restarts. */
@Component
class HikeEmailQueue(
    private val pending: PendingEmailRepository,
    private val smtp: MailEmailService
) : EmailService {
    override fun sendEmail(email: String, content: String) = enqueue(email, content)

    fun enqueue(email: String, content: String) {
        require(email.isNotBlank()) { "Recipient email is required" }
        pending.save(PendingEmail(recipient = email, content = content))
    }

    @Scheduled(fixedDelayString = "\${app.mail.retry-delay-ms:5000}")
    fun deliverPending() {
        pending.findAll().forEach { message ->
            try {
                smtp.sendEmail(message.recipient, message.content)
                pending.deleteById(message.id)
            } catch (exception: org.springframework.mail.MailException) {
                logger.warn("Email delivery unavailable; queued message will be retried")
            }
        }
    }

    private companion object { val logger = LoggerFactory.getLogger(HikeEmailQueue::class.java) }
}

@Component
class HikeCancellationEmailAdapter(
    private val profiles: ProfileFacade,
    private val hikes: HikeFacade,
    private val email: HikeEmailQueue,
) : HikeEmailService, FailedHikeNotificationStore {
    override fun sendCancellation(hikeId: UUID, hikerId: UUID, reason: String): Boolean {
        val recipient = requireNotNull(profiles.getHikerEmailAddress(hikerId)) { "Hiker email is unavailable" }
        val title = requireNotNull(hikes.getHike(hikeId)).title
        email.enqueue(recipient, "Hike cancelled\nThe hike '$title' has been cancelled. Reason: $reason")
        return true
    }

    override fun retainForRetry(notice: CancellationNotice) {
        sendCancellation(notice.hikeId, notice.hikerId, notice.reason)
    }
}
