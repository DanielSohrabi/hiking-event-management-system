package seg3102.carhms.adapters.services

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.ArgumentCaptor
import org.mockito.Mockito
import org.springframework.mail.SimpleMailMessage
import org.springframework.mail.javamail.JavaMailSender

class MailEmailServiceTest {

    @Test
    fun `uses notification first line as subject and sends to the requested recipient`() {
        val sender = Mockito.mock(JavaMailSender::class.java)
        val service = MailEmailService(sender, "noreply@example.test")

        service.sendEmail("hiker@example.test", "Waitlist update\nA spot opened for you.")

        val message = ArgumentCaptor.forClass(SimpleMailMessage::class.java)
        Mockito.verify(sender).send(message.capture())
        assertEquals("noreply@example.test", message.value.from)
        assertEquals(listOf("hiker@example.test"), message.value.to?.toList())
        assertEquals("Waitlist update", message.value.subject)
        assertEquals("A spot opened for you.", message.value.text)
    }
}
