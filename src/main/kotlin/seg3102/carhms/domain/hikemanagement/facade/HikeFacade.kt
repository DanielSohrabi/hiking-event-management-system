package seg3102.carhms.domain.hikemanagement.facade

import java.util.UUID

interface HikeFacade {
    fun getHikeStatus(hikeId: UUID): String
    fun getSignupStatus(hikeId: UUID, signupId: UUID): String
    fun cancelSignup(hikeId: UUID, signupId: UUID): Boolean
}

