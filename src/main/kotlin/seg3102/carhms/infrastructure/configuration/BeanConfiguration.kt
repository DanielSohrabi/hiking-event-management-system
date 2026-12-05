package seg3102.carhms.infrastructure.configuration

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import seg3102.carhms.application.services.DomainEventEmitter
import seg3102.carhms.application.services.EmailService
import seg3102.carhms.application.services.TokenRevocationService
import seg3102.carhms.application.usecases.BrowseHikes
import seg3102.carhms.application.usecases.CancelSignUp
import seg3102.carhms.application.usecases.RegisterHiker
import seg3102.carhms.application.usecases.SignOut
import seg3102.carhms.application.usecases.SignUpForHike
import seg3102.carhms.application.usecases.UpdateHiker
import seg3102.carhms.application.usecases.ViewHiker
import seg3102.carhms.application.usecases.impl.BrowseHikesImpl
import seg3102.carhms.application.usecases.impl.CancelSignUpImpl
import seg3102.carhms.application.usecases.impl.RegisterHikerImpl
import seg3102.carhms.application.usecases.impl.SignOutImpl
import seg3102.carhms.application.usecases.impl.SignUpForHikeImpl
import seg3102.carhms.application.usecases.impl.UpdateHikerImpl
import seg3102.carhms.application.usecases.impl.ViewHikerImpl
import seg3102.carhms.domain.hikemanagement.facade.HikeFacade
import seg3102.carhms.domain.notificationsystem.facade.NotificationFacade
import seg3102.carhms.domain.notificationsystem.facade.impl.NotificationFacadeImpl
import seg3102.carhms.domain.notificationsystem.factories.NotificationFactory
import seg3102.carhms.domain.notificationsystem.repositories.NotificationRepository
import seg3102.carhms.domain.profilemanagement.facade.ProfileFacade
import seg3102.carhms.domain.profilemanagement.facade.impl.ProfileFacadeImpl
import seg3102.carhms.domain.profilemanagement.factories.HikerFactory
import seg3102.carhms.domain.profilemanagement.repositories.HikerRepository
import seg3102.carhms.domain.userauthentication.facade.UserAccountFacade
import seg3102.carhms.domain.userauthentication.facade.impl.UserAccountFacadeImpl
import seg3102.carhms.domain.userauthentication.factories.UserAccountFactory
import seg3102.carhms.domain.userauthentication.repositories.InvitationRepository
import seg3102.carhms.domain.userauthentication.repositories.UserAccountRepository
import java.time.Clock

@Configuration
class BeanConfiguration {

    @Bean
    fun userAccountFacade(
        userAccountFactory: UserAccountFactory,
        userAccountRepository: UserAccountRepository,
        invitationRepository: InvitationRepository,
    ): UserAccountFacade = UserAccountFacadeImpl(
        userAccountFactory = userAccountFactory,
        userAccountRepository = userAccountRepository,
        invitationRepository = invitationRepository,
    )

    @Bean
    fun profileFacade(
        hikerRepository: HikerRepository,
        hikerFactory: HikerFactory,
        eventEmitter: DomainEventEmitter,
    ): ProfileFacade = ProfileFacadeImpl(
        hikerRepository = hikerRepository,
        hikerFactory = hikerFactory,
        eventEmitter = eventEmitter,
    )

    @Bean
    fun registerHiker(
        userAccountFacade: UserAccountFacade,
        profileFacade: ProfileFacade,
    ): RegisterHiker = RegisterHikerImpl(
        userAccountFacade = userAccountFacade,
        profileFacade = profileFacade,
    )

    @Bean
    fun browseHikes(
        profileFacade: ProfileFacade,
        hikeFacade: HikeFacade,
    ): BrowseHikes = BrowseHikesImpl(profileFacade, hikeFacade)

    @Bean
    fun signUpForHike(
        hikeFacade: HikeFacade,
        profileFacade: ProfileFacade,
        clock: Clock,
    ): SignUpForHike = SignUpForHikeImpl(hikeFacade, profileFacade, clock)

    @Bean
    fun signOut(tokenRevocationService: TokenRevocationService): SignOut =
        SignOutImpl(tokenRevocationService)

    @Bean
    fun cancelSignUp(
        hikeFacade: HikeFacade
    ): CancelSignUp = CancelSignUpImpl(hikeFacade)

    @Bean
    fun updateHiker(
        profileFacade: ProfileFacade,
        userAccountFacade: UserAccountFacade,
    ): UpdateHiker = UpdateHikerImpl(profileFacade, userAccountFacade)

    @Bean
    fun viewHiker(
        profileFacade: ProfileFacade,
    ): ViewHiker = ViewHikerImpl(profileFacade)

    @Bean
    fun notificationFacade(
        notificationFactory: NotificationFactory,
        emailService: EmailService,
        notificationRepository: NotificationRepository
    ): NotificationFacade = NotificationFacadeImpl(
        notificationFactory,
        emailService,
        notificationRepository
    )
}
