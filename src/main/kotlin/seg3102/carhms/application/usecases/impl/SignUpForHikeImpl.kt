package seg3102.carhms.application.usecases.impl

import seg3102.carhms.application.dtos.queries.DifficultyLevel
import seg3102.carhms.application.dtos.queries.MembershipStatus
import seg3102.carhms.application.dtos.queries.SignUpHikeDto
import seg3102.carhms.application.dtos.queries.SkillLevel
import seg3102.carhms.application.services.EmailService
import seg3102.carhms.application.usecases.SignUpForHike
import seg3102.carhms.domain.hikemanagement.entities.HikeStatus
import seg3102.carhms.domain.hikemanagement.entities.SignUpStatus
import seg3102.carhms.domain.hikemanagement.facade.HikeFacade
import seg3102.carhms.domain.profilemanagement.facade.ProfileFacade
import java.util.UUID

class SignUpForHikeImpl(
    private val hikeFacade: HikeFacade,
    private val profileFacade: ProfileFacade,
    private val emailService: EmailService
) : SignUpForHike {

    override fun signUpForHike(signUpInfo: SignUpHikeDto): String {
        val hikeId = UUID.fromString(signUpInfo.hikeId)
        val hikerId = UUID.fromString(signUpInfo.hikerId)
        val hikeValidation = hikeFacade.validateHike(hikeId)
            ?: throw IllegalArgumentException("Hike does not exist")
        val hikerValidation = profileFacade.validateHiker(hikerId)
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
        val email = profileFacade.getHikerEmailAddress(hikerId)
            ?: throw IllegalStateException("Hiker does not have an email address")

        val signUp = hikeFacade.processSignUp(hikeId, hikerId)
            ?: throw IllegalStateException("Unable to process sign-up")

        val message = when (signUp.status) {
            SignUpStatus.CONFIRMED ->
                "Your sign-up for ${hike.title} is confirmed."
            SignUpStatus.WAITLISTED -> {
                val position = hike.getWaitlistPosition(signUp.id)
                    ?: throw IllegalStateException("Waitlisted sign-up is missing")
                "Hike sign-up waitlisted; waitlist position: $position"
            }
            SignUpStatus.CANCELLED -> error("A new sign-up cannot be cancelled")
        }
        emailService.sendEmail(email, message)
        return signUp.id.toString()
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
