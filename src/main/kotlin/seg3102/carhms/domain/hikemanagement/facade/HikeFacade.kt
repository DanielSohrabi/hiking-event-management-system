package seg3102.carhms.domain.hikemanagement.facade

import seg3102.carhms.application.dtos.queries.HikeQueryDto
import seg3102.carhms.application.dtos.queries.SkillLevel
import seg3102.carhms.domain.hikemanagement.entities.Hike
import seg3102.carhms.domain.hikemanagement.entities.HikeStatus
import seg3102.carhms.domain.hikemanagement.entities.SignUpStatus
import seg3102.carhms.domain.hikemanagement.entities.SignUp
import java.util.UUID

interface HikeFacade {
    fun getHike(hikeId: UUID): Hike?
    fun validateHike(hikeId: UUID): Pair<HikeStatus, String>?
    fun getHikeStatus(hikeId: UUID): HikeStatus?
    fun getSignUpStatus(hikeId: UUID, signUpId: UUID): SignUpStatus?
    fun processSignUp(hikeId: UUID, hikerId: UUID): SignUp?
    fun cancelSignUp(hikeId: UUID, signUpId: UUID): UUID?
    fun closeHike(hikeId: UUID): Boolean
    fun queryHike(hikeQuery: HikeQueryDto, skillLevel: SkillLevel ?= null): List<Hike>?
}
