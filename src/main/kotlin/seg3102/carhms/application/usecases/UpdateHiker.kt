package seg3102.carhms.application.usecases

import seg3102.carhms.application.dtos.queries.HikerInfoDto
import seg3102.carhms.application.dtos.queries.StatusInfoDto 
import seg3102.carhms.application.dtos.queries.CertificationInfoDto 
 
import java.util.UUID

interface UpdateHiker {
    
    fun updatePersonalInformation(hikerId: UUID, hikerInfo: HikerInfoDto)
    fun updateMembershipStatus(administratorId: UUID, hikerId: UUID, statusInfo: StatusInfoDto )
    fun recordLeaderCertification(administratorId: UUID, hikerId: UUID, certificationInfo: CertificationInfoDto )

}