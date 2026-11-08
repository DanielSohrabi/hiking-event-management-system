package seg3102.carhms.contracts.testStubs.services

import seg3102.carhms.application.services.EmailService

class EmailServiceStub : EmailService {
    val messages = mutableListOf<Pair<String, String>>()

    override fun sendEmail(email: String, content: String) {
        messages.add(email to content)
    }
}
