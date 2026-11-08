package seg3102.carhms.domain.profilemanagement.factories

import seg3102.carhms.application.dtos.queries.CertificationInfoDto
import seg3102.carhms.application.dtos.queries.HikerCreateDto
import seg3102.carhms.domain.profilemanagement.entities.Hiker
import seg3102.carhms.domain.profilemanagement.entities.LeaderCertification
import java.util.UUID

interface HikerFactory {
    fun createHiker(hikerInfo: HikerCreateDto, accountId: UUID): Hiker
    fun createLeaderCertification(certificationInfo: CertificationInfoDto): LeaderCertification
}
