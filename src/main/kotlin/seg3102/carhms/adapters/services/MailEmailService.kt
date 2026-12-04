package seg3102.carhms.adapters.services

import org.springframework.beans.factory.annotation.Value
import org.springframework.mail.SimpleMailMessage
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.stereotype.Component
import seg3102.carhms.application.services.EmailService

@Component
class MailEmailService(
    private val mailSender: JavaMailSender,
    @Value("\${app.mail.from:noreply@pathfinder.local}")
    private val fromAddress: String
) : EmailService {

    override fun sendEmail(email: String, content: String) {
        require(email.isNotBlank()) { "Recipient email is required" }

        val lines = content.split('\n', limit = 2)
        val subject = if (lines.size == 2 && lines[0].isNotBlank()) {
            lines[0]
        } else {
            "PathFinder notification"
        }
        val body = if (lines.size == 2) lines[1] else content

        mailSender.send(
            SimpleMailMessage().apply {
                setFrom(fromAddress)
                setTo(email)
                setSubject(subject)
                setText(body)
            }
        )
    }
}
