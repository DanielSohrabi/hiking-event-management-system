package seg3102.carhms.adapters.factories

import org.springframework.stereotype.Component
import seg3102.carhms.domain.hikemanagement.entities.SignUp
import seg3102.carhms.domain.hikemanagement.entities.SignUpStatus
import seg3102.carhms.domain.hikemanagement.factories.SignUpFactory
import java.time.LocalDateTime
import java.util.UUID

@Component
class SignUpFactoryImpl : SignUpFactory {
    override fun create(hikerId: UUID, joinedAt: LocalDateTime, status: SignUpStatus): SignUp =
        SignUp(UUID.randomUUID(), hikerId, joinedAt, status)
}
