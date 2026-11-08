package seg3102.carhms.application.services

interface EmailService {
    fun sendEmail(email: String, content: String)
}
