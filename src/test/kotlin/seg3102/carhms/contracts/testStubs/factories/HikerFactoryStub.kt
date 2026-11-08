package seg3102.carhms.contracts.testStubs.factories

import seg3102.carhms.application.dtos.queries.CertificationInfoDto
import seg3102.carhms.application.dtos.queries.HikerCreateDto
import seg3102.carhms.domain.profilemanagement.entities.Hiker
import seg3102.carhms.domain.profilemanagement.entities.LeaderCertification
import seg3102.carhms.domain.profilemanagement.factories.HikerFactory
import java.util.UUID

class HikerFactoryStub : HikerFactory {
    override fun createHiker(hikerInfo: HikerCreateDto, accountId: UUID): Hiker {
        throw UnsupportedOperationException("Hiker creation is not used by these contracts")
    }

    override fun createLeaderCertification(certificationInfo: CertificationInfoDto) =
        LeaderCertification(
            UUID.randomUUID(),
            certificationInfo.certificateNumber,
            certificationInfo.issueDate,
            certificationInfo.expiryDate,
            certificationInfo.organizerLevel
        )
}
