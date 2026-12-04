package seg3102.carhms.domain.hikemanagement.factories

import seg3102.carhms.domain.hikemanagement.entities.SignUp
import seg3102.carhms.domain.hikemanagement.entities.SignUpStatus
import java.time.LocalDateTime
import java.util.UUID

interface SignUpFactory {
    fun create(hikerId: UUID, joinedAt: LocalDateTime, status: SignUpStatus): SignUp
}
