package seg3102.carhms.domain.profilemanagement.factories

import seg3102.carhms.application.dtos.queries.CertificationInfoDto
import seg3102.carhms.domain.profilemanagement.entities.LeaderCertification

interface LeaderCertificationFactory {
    fun createCertification(certificationInfo: CertificationInfoDto): LeaderCertification
}
