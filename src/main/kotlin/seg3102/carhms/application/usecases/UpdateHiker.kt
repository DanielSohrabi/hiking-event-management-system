package seg3102.carhms.application.usecases

import seg3102.carhms.application.dtos.queries.HikerInfoDto
import seg3102.carhms.application.dtos.queries.StatusInfoDto 
import seg3102.carhms.application.dtos.queries.CertificationInfoDto 
 
import java.util.UUID

interface UpdateHiker {
    
    fun updateHiker(hikerId: UUID, hikerInfo: HikerInfoDto): Boolean
    fun updateMembershipStatus(adminId: UUID, hikerId: UUID, statusInfo: StatusInfoDto): Boolean
    fun recordLeaderCertification(adminId: UUID, hikerId: UUID, certificationInfo: CertificationInfoDto): Boolean

}