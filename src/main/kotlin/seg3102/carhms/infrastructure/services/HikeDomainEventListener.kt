package seg3102.carhms.infrastructure.services

import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component
import seg3102.carhms.application.services.EmailService
import seg3102.carhms.domain.notificationsystem.facade.NotificationFacade
import seg3102.carhms.domain.hikemanagement.events.CancelledSignUp
import seg3102.carhms.domain.hikemanagement.events.HikeBecameFull
import seg3102.carhms.domain.hikemanagement.events.HikeClosed
import seg3102.carhms.domain.hikemanagement.events.HikeEvent
import seg3102.carhms.domain.hikemanagement.events.SignUpCreated
import seg3102.carhms.domain.hikemanagement.events.SignUpPromoted
import seg3102.carhms.domain.hikemanagement.entities.SignUpStatus
import seg3102.carhms.domain.hikemanagement.facade.HikeFacade
import seg3102.carhms.domain.profilemanagement.facade.ProfileFacade

@Component
class HikeDomainEventListener(
    private val hikeFacade: HikeFacade,
    private val profileFacade: ProfileFacade,
    private val emailService: EmailService,
    private val notificationFacade: NotificationFacade
) {

    @EventListener
    fun onSignUpCreated(event: SignUpCreated) {
        val hike = requireNotNull(hikeFacade.getHike(event.hikeId)) {
            "Hike ${event.hikeId} was not found for its sign-up event"
        }
        val email = emailFor(event.hikerId)
        val content = when (event.status) {
            SignUpStatus.CONFIRMED ->
                "Sign-up confirmed\nYour sign-up for '${hike.title}' is confirmed."
            SignUpStatus.WAITLISTED -> {
                val position = requireNotNull(hike.getWaitlistPosition(event.signUpId)) {
                    "Waitlisted sign-up ${event.signUpId} has no waitlist position"
                }
                "Waitlist update\nHike sign-up waitlisted; waitlist position: $position"
            }
            SignUpStatus.CANCELLED -> error("A newly created sign-up cannot be cancelled")
        }
        emailService.sendEmail(email, content)
    }

    @EventListener
    fun onHikeBecameFull(event: HikeBecameFull) {
        val hike = requireNotNull(hikeFacade.getHike(event.hikeId)) {
            "Hike ${event.hikeId} was not found for its full event"
        }
        val email = emailFor(hike.creatorId)
        emailService.sendEmail(
            email,
            "Hike is full\nYour hike '${hike.title}' has reached its capacity."
        )
    }

    @EventListener
    fun onHikeClosed(event: HikeClosed) {
        val hike = requireNotNull(hikeFacade.getHike(event.hikeId)) {
            "Hike ${event.hikeId} was not found for its closed event"
        }
        hike.confirmedSignUps().forEach { signUp ->
            emailService.sendEmail(
                emailFor(signUp.hikerId),
                "Registration closed\nRegistration for '${hike.title}' is now closed."
            )
        }
    }

    @EventListener
    fun onHikeEvent(event: HikeEvent) {
        when (event.type) {
            "HikeCreated" -> {
                val hike = requireNotNull(hikeFacade.getHike(event.hikeId)) {
                    "Hike ${event.hikeId} was not found for its created event"
                }
                emailService.sendEmail(
                    emailFor(hike.creatorId),
                    "Hike created\nYour hike '${hike.title}' has been created."
                )
            }
            "SignUpCancelled" -> {
                val hikerId = requireNotNull(event.hikerId) {
                    "Cancelled sign-up event is missing its hiker ID"
                }
                val hike = requireNotNull(hikeFacade.getHike(event.hikeId)) {
                    "Hike ${event.hikeId} was not found for its cancellation event"
                }
                emailService.sendEmail(
                    emailFor(hikerId),
                    "Sign-up cancelled\nYour sign-up for '${hike.title}' was cancelled because the hike was cancelled."
                )
            }
            "HikeCancelled" -> {
                val hike = requireNotNull(hikeFacade.getHike(event.hikeId)) {
                    "Hike ${event.hikeId} was not found for its cancellation event"
                }
                emailService.sendEmail(
                    emailFor(hike.creatorId),
                    "Hike cancelled\nYour hike '${hike.title}' has been cancelled."
                )
            }
        }
    }

    @EventListener
    fun onSignUpCancelled(event: CancelledSignUp) {
        val hike = requireNotNull(hikeFacade.getHike(event.hikeId)) {
            "Hike ${event.hikeId} was not found for its cancellation event"
        }
        emailService.sendEmail(
            emailFor(event.hikerId),
            "Sign-up cancelled\nYour sign-up for '${hike.title}' has been cancelled."
        )
    }

    @EventListener
    fun onSignUpPromoted(event: SignUpPromoted) {
        val hike = requireNotNull(hikeFacade.getHike(event.hikeId)) {
            "Hike ${event.hikeId} was not found for its promotion event"
        }
        notificationFacade.waitListPromotion(
            event.hikerId,
            emailFor(event.hikerId),
            hike.id
        )
    }

    private fun emailFor(hikerId: java.util.UUID): String =
        requireNotNull(profileFacade.getHikerEmailAddress(hikerId)) {
            "Hiker $hikerId does not have an email address"
        }
}
