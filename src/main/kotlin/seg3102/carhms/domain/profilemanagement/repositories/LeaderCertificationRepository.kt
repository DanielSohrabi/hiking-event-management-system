package seg3102.carhms.domain.profilemanagement.repositories

import seg3102.carhms.domain.profilemanagement.entities.LeaderCertification
import java.util.UUID

interface LeaderCertificationRepository {
    fun find(certificationId: UUID): LeaderCertification?
    fun save(certification: LeaderCertification)
}
