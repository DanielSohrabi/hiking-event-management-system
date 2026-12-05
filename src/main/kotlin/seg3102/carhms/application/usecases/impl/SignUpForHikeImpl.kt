package seg3102.carhms.application.usecases.impl

import seg3102.carhms.application.dtos.queries.DifficultyLevel
import seg3102.carhms.application.dtos.queries.MembershipStatus
import seg3102.carhms.application.dtos.queries.SignUpHikeDto
import seg3102.carhms.application.dtos.queries.SignUpHikeResultDto
import seg3102.carhms.application.dtos.queries.SkillLevel
import seg3102.carhms.application.usecases.SignUpForHike
import seg3102.carhms.domain.hikemanagement.entities.HikeStatus
import seg3102.carhms.domain.hikemanagement.entities.SignUpStatus
import seg3102.carhms.domain.hikemanagement.facade.HikeFacade
import seg3102.carhms.domain.profilemanagement.facade.ProfileFacade
import java.time.Clock
import java.time.LocalDateTime
import java.util.UUID

class SignUpForHikeImpl(
    private val hikeFacade: HikeFacade,
    private val profileFacade: ProfileFacade,
    private val clock: Clock = Clock.systemDefaultZone(),
) : SignUpForHike {

    override fun signUpForHike(signUpInfo: SignUpHikeDto): SignUpHikeResultDto {
        val hikeId = UUID.fromString(signUpInfo.hikeId)
        val hikerId = UUID.fromString(signUpInfo.hikerId)
        val hikeValidation = hikeFacade.validateHike(hikeId)
            ?: throw IllegalArgumentException("Hike does not exist")
        val hiker = profileFacade.getUser(hikerId) ?: profileFacade.getUserByAccountId(hikerId)
            ?: throw IllegalArgumentException("Hiker does not exist")
        val hikerValidation = profileFacade.validateHiker(hiker.id)
            ?: throw IllegalArgumentException("Hiker does not exist")

        require(
            hikeValidation.first == HikeStatus.OPEN ||
                hikeValidation.first == HikeStatus.FULL
        ) {
            "Hike is not open for sign-up"
        }
        require(hikerValidation.first == MembershipStatus.ACTIVE) {
            "Hiker must have an active membership"
        }
        require(isDifficultyEligible(hikeValidation.second, hikerValidation.second)) {
            "Hike difficulty exceeds the hiker's skill level"
        }
        val hike = hikeFacade.getHike(hikeId)
            ?: throw IllegalStateException("Hike disappeared during sign-up validation")
        require(LocalDateTime.now(clock).isBefore(hike.schedule.registrationDeadline)) {
            "The registration deadline has passed"
        }
        profileFacade.getHikerEmailAddress(hiker.id)
            ?: throw IllegalStateException("Hiker does not have an email address")

        val signUp = hikeFacade.processSignUp(hikeId, hiker.id)
            ?: throw IllegalStateException("Unable to process sign-up")
        val updatedHike = hikeFacade.getHike(hikeId)
            ?: throw IllegalStateException("Hike disappeared after sign-up")
        return SignUpHikeResultDto(
            signUpId = signUp.id.toString(),
            signUpStatus = signUp.status.name,
            hikeStatus = updatedHike.status.name,
            waitlistPosition = if (signUp.status == SignUpStatus.WAITLISTED) {
                updatedHike.getWaitlistPosition(signUp.id)
            } else {
                null
            },
        )
    }

    private fun isDifficultyEligible(
        hikeDifficulty: String,
        skillLevel: SkillLevel
    ): Boolean {
        val difficulty = DifficultyLevel.entries.firstOrNull {
            it.name.equals(hikeDifficulty, ignoreCase = true)
        } ?: throw IllegalArgumentException("Hike has an invalid difficulty")

        return difficulty.ordinal <= skillLevel.ordinal + 1
    }
}
