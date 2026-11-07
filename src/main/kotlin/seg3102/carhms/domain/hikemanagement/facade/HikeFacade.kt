package seg3102.carhms.domain.hikemanagement.facade

import seg3102.carhms.domain.hikemanagement.entities.HikeStatus
import seg3102.carhms.domain.hikemanagement.entities.SignUpStatus
import java.util.UUID

interface HikeFacade {
    fun getHikeStatus(hikeId: UUID): HikeStatus
    fun getSignupStatus(hikeId: UUID, signUpId: UUID): SignUpStatus
    fun cancelSignUp(hikeId: UUID, signUpId: UUID): Boolean
}

