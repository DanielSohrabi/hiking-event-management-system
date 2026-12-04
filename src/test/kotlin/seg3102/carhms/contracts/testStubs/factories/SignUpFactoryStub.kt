package seg3102.carhms.contracts.testStubs.factories

import seg3102.carhms.domain.hikemanagement.entities.SignUp
import seg3102.carhms.domain.hikemanagement.entities.SignUpStatus
import seg3102.carhms.domain.hikemanagement.factories.SignUpFactory
import java.time.LocalDateTime
import java.util.UUID

class SignUpFactoryStub : SignUpFactory {
    override fun create(hikerId: UUID, joinedAt: LocalDateTime, status: SignUpStatus): SignUp =
        SignUp(UUID.randomUUID(), hikerId, joinedAt, status)
}
