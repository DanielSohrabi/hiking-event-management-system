package seg3102.carhms.domain.hikemanagement.facade

import seg3102.carhms.application.dtos.queries.HikeQueryDto
import seg3102.carhms.application.dtos.queries.SkillLevel
import seg3102.carhms.domain.hikemanagement.entities.Hike
import seg3102.carhms.domain.hikemanagement.entities.HikeStatus
import seg3102.carhms.domain.hikemanagement.entities.SignUpStatus
import seg3102.carhms.domain.hikemanagement.entities.SignUp
import seg3102.carhms.domain.hikemanagement.valueobjects.HikeSpecification
import java.time.LocalDateTime
import java.util.UUID

interface HikeFacade {
    fun create(specification: HikeSpecification, now: LocalDateTime): UUID
    fun cancel(id: UUID, userId: UUID, isAdministrator: Boolean, reason: String, now: LocalDateTime): List<UUID>
    fun getHike(hikeId: UUID): Hike?
    fun getAllHikes(): List<Hike>
    fun validateHike(hikeId: UUID): Pair<HikeStatus, String>?
    fun getHikeStatus(hikeId: UUID): HikeStatus?
    fun getSignUpStatus(hikeId: UUID, signUpId: UUID): SignUpStatus?
    fun processSignUp(hikeId: UUID, hikerId: UUID): SignUp?
    fun cancelSignUp(hikeId: UUID, signUpId: UUID): UUID?
    fun closeHike(hikeId: UUID, actorId: UUID? = null): Boolean
    fun queryHike(hikeQuery: HikeQueryDto, skillLevel: SkillLevel ?= null): List<Hike>?
}
