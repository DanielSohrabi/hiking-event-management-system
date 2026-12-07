package seg3102.carhms.infrastructure.configuration

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.scheduling.annotation.EnableScheduling
import org.springframework.web.client.RestTemplate
import tools.jackson.databind.json.JsonMapper
import seg3102.carhms.application.services.DomainEventEmitter
import seg3102.carhms.application.services.HikeTriggerService
import seg3102.carhms.application.usecases.CloseHike
import seg3102.carhms.application.usecases.SendHikeReminder
import seg3102.carhms.application.usecases.impl.CloseHikeImpl
import seg3102.carhms.application.usecases.impl.SendHikeReminderImpl
import seg3102.carhms.domain.hikemanagement.facade.HikeFacade
import seg3102.carhms.domain.hikemanagement.facade.impl.HikeFacadeImpl
import seg3102.carhms.domain.hikemanagement.factories.HikeFactory
import seg3102.carhms.domain.hikemanagement.factories.SignUpFactory
import seg3102.carhms.domain.hikemanagement.repositories.HikeRepository
import seg3102.carhms.domain.notificationsystem.facade.NotificationFacade
import seg3102.carhms.domain.profilemanagement.facade.ProfileFacade
import seg3102.carhms.domain.trail.facade.TrailFacade
import seg3102.carhms.domain.trail.facade.impl.TrailFacadeImpl
import seg3102.carhms.domain.trail.repositories.TrailRepository
import seg3102.carhms.domain.weathermanagement.facade.WeatherFacade
import seg3102.carhms.domain.weathermanagement.facade.impl.WeatherFacadeImpl
import seg3102.carhms.domain.weathermanagement.factories.WeatherForecastFactory
import seg3102.carhms.domain.weathermanagement.factories.impl.WeatherForecastFactoryImpl
import seg3102.carhms.domain.weathermanagement.repositories.WeatherForecastRepository
import seg3102.carhms.domain.weathermanagement.services.WeatherService
import java.time.Clock
import java.time.Duration
import java.time.ZoneId

@Configuration
@EnableScheduling
class AutomationConfiguration {

    @Bean
    fun objectMapper(): JsonMapper = JsonMapper.builder().build()

    @Bean
    fun restTemplate(): RestTemplate {
        val requestFactory = SimpleClientHttpRequestFactory().apply {
            setConnectTimeout(Duration.ofSeconds(2))
            setReadTimeout(Duration.ofSeconds(3))
        }
        return RestTemplate(requestFactory)
    }

    @Bean
    fun applicationClock(
        @Value("\${app.scheduler.time-zone:America/Toronto}") timeZone: String
    ): Clock = Clock.system(ZoneId.of(timeZone))

    @Bean
    fun hikeFacade(
        hikeRepository: HikeRepository,
        eventEmitter: DomainEventEmitter,
        hikeFactory: HikeFactory,
        signUpFactory: SignUpFactory
    ): HikeFacade = HikeFacadeImpl(hikeRepository, eventEmitter, hikeFactory, signUpFactory)

    @Bean
    fun trailFacade(trailRepository: TrailRepository): TrailFacade = TrailFacadeImpl(trailRepository)

    @Bean
    fun weatherForecastFactory(): WeatherForecastFactory = WeatherForecastFactoryImpl()

    @Bean
    fun weatherFacade(
        weatherService: WeatherService,
        weatherForecastFactory: WeatherForecastFactory,
        weatherForecastRepository: WeatherForecastRepository
    ): WeatherFacade = WeatherFacadeImpl(weatherService, weatherForecastFactory, weatherForecastRepository)

    @Bean
    fun closeHike(hikeFacade: HikeFacade): CloseHike = CloseHikeImpl(hikeFacade)

    @Bean
    fun sendHikeReminder(
        hikeFacade: HikeFacade,
        trailFacade: TrailFacade,
        weatherFacade: WeatherFacade,
        profileFacade: ProfileFacade,
        notificationFacade: NotificationFacade
    ): SendHikeReminder = SendHikeReminderImpl(
        hikeFacade,
        trailFacade,
        weatherFacade,
        profileFacade,
        notificationFacade
    )

    @Bean
    fun hikeTriggerService(
        hikeFacade: HikeFacade,
        closeHike: CloseHike,
        sendHikeReminder: SendHikeReminder,
        clock: Clock
    ): HikeTriggerService = HikeTriggerService(hikeFacade, closeHike, sendHikeReminder, clock)
}
