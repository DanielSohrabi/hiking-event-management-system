package seg3102.carhms.contracts.steps

import io.cucumber.java.Before
import io.cucumber.java.en.And
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import seg3102.carhms.application.usecases.impl.CancelSignUpImpl
import seg3102.carhms.application.usecases.impl.CloseHikeImpl
import seg3102.carhms.application.usecases.impl.SendHikeReminderImpl
import seg3102.carhms.domain.hikemanagement.entities.Hike
import seg3102.carhms.domain.hikemanagement.entities.HikeStatus
import seg3102.carhms.domain.hikemanagement.entities.SignUp
import seg3102.carhms.domain.hikemanagement.entities.SignUpStatus
import seg3102.carhms.domain.hikemanagement.facade.impl.HikeFacadeImpl
import seg3102.carhms.domain.hikemanagement.valueobjects.HikeSchedule
import seg3102.carhms.domain.hikemanagement.valueobjects.MeetingPoint
import seg3102.carhms.domain.notificationsystem.facade.impl.NotificationFacadeImpl
import seg3102.carhms.contracts.testStubs.factories.*
import seg3102.carhms.domain.trail.entities.DifficultyLevel
import seg3102.carhms.domain.trail.entities.Trail
import seg3102.carhms.domain.trail.facade.impl.TrailFacadeImpl
import seg3102.carhms.domain.trail.valueobjects.OpenSeason
import seg3102.carhms.domain.trail.valueobjects.Season
import seg3102.carhms.domain.trail.valueobjects.TrailLocation
import seg3102.carhms.domain.trail.valueobjects.TrailRoute
import seg3102.carhms.domain.weathermanagement.facade.impl.WeatherFacadeImpl
import seg3102.carhms.domain.weathermanagement.services.WeatherData
import seg3102.carhms.domain.weathermanagement.entities.WeatherForecast
import seg3102.carhms.contracts.testStubs.repositories.*
import seg3102.carhms.contracts.testStubs.services.*
import seg3102.carhms.domain.profilemanagement.facade.impl.ProfileFacadeImpl
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Duration
import java.util.UUID

class StepsDefinition {
    private lateinit var hikeRepository: HikeRepositoryStub
    private lateinit var trailRepository: TrailRepositoryStub
    private lateinit var hikerRepository: HikerRepositoryStub
    private lateinit var notificationRepository: NotificationRepositoryStub
    private lateinit var weatherForecastRepository: WeatherForecastRepositoryStub
    private lateinit var emailService: EmailServiceStub
    private lateinit var weatherService: WeatherServiceStub
    private lateinit var hike: Hike
    private lateinit var hikeFacade: HikeFacadeImpl
    private lateinit var profileFacade: ProfileFacadeImpl
    private lateinit var closeHike: CloseHikeImpl
    private lateinit var sendReminder: SendHikeReminderImpl

    @Before
    fun setUp() {
        hikeRepository = HikeRepositoryStub()
        trailRepository = TrailRepositoryStub()
        hikerRepository = HikerRepositoryStub()
        notificationRepository = NotificationRepositoryStub()
        weatherForecastRepository = WeatherForecastRepositoryStub()
        emailService = EmailServiceStub()
        weatherService = WeatherServiceStub()

        val eventEmitter = EventEmitterStub()
        hikeFacade = HikeFacadeImpl(hikeRepository, eventEmitter)
        val trailFacade = TrailFacadeImpl(trailRepository)
        profileFacade = ProfileFacadeImpl(hikerRepository, HikerFactoryStub(), eventEmitter)
        val weatherFacade = WeatherFacadeImpl(
            weatherService,
            WeatherForecastFactoryStub(),
            weatherForecastRepository
        )
        val notificationFacade = NotificationFacadeImpl(
            NotificationFactoryStub(),
            emailService,
            notificationRepository
        )
        closeHike = CloseHikeImpl(hikeFacade)
        sendReminder = SendHikeReminderImpl(
            hikeFacade,
            trailFacade,
            weatherFacade,
            profileFacade,
            notificationFacade
        )
    }

    @Given("a scheduled hike exists")
    fun aScheduledHikeExists() {
        val hikeId = UUID.randomUUID()
        val trailId = UUID.randomUUID()
        val hikerId = UUID.randomUUID()
        hike = Hike(
            id = hikeId,
            creatorId = UUID.randomUUID(),
            trailId = trailId,
            title = "Morning Hike",
            description = "Contract hike",
            capacity = 10,
            difficulty = DifficultyLevel.EASY.name,
            schedule = HikeSchedule(
                startDate = LocalDateTime.now().plusDays(1),
                duration = Duration.ofHours(2),
                registrationDeadline = LocalDateTime.now()
            ),
            meetingPoint = MeetingPoint(45.4, -75.7)
        )
        hikeRepository.save(hike)
        trailRepository.save(Trail(
            id = trailId,
            name = "Pine Trail",
            type = "Loop",
            surface = "Natural",
            difficulty = DifficultyLevel.EASY,
            parkingAvail = true,
            hikingPermitted = true,
            openSeason = OpenSeason(Season.YEAR, "January", "December"),
            trailLocation = TrailLocation("North", "Ottawa"),
            trailRoute = TrailRoute(45.4, -75.7, "Pine Trail route")
        ))
        hikerRepository.addEmail(hikerId, "hiker@example.com")
        hike.signUps.add(
            SignUp(UUID.randomUUID(), hikerId, LocalDateTime.now(), SignUpStatus.CONFIRMED)
        )
    }

    @Given("the registration deadline for the hike has been reached")
    fun registrationDeadlineReached() = Unit

    @Given("at least one hiker has a confirmed sign-up for the scheduled hike")
    fun confirmedHikerExists() {
        if (hike.signUps.isEmpty()) {
            val hikerId = UUID.randomUUID()
            hikerRepository.addEmail(hikerId, "hiker@example.com")
            hike.signUps.add(
                SignUp(UUID.randomUUID(), hikerId, LocalDateTime.now(), SignUpStatus.CONFIRMED)
            )
        }
    }

    @Given("the current time is within the day before the scheduled hike is set to take place")
    fun withinDayBeforeHike() = Unit

    @Given("the forecast for the hike's day predicts rain or snow")
    fun forecastPredictsPrecipitation() {
        weatherService.data = WeatherData("Rain", true, 12.0, "C")
    }

    @Given("the forecast for the hike's day does not predict rain or snow")
    fun forecastIsClear() {
        weatherService.data = WeatherData("Clear", false, 20.0, "C")
    }

    @Given("the forecast for the hike's day is unobtainable")
    fun forecastIsUnobtainable() {
        weatherService.data = null
    }

    @When("the application command closeHike is invoked")
    fun invokeCloseHike() {
        assertTrue(closeHike.closeHike(hike.id))
    }

    @When("the application command sendHikeReminder is invoked")
    fun invokeSendHikeReminder() {
        assertTrue(sendReminder.sendHikeReminder(hike.id))
    }

    @Then("the hike is marked as {string} within the system")
    fun hikeIsMarkedClosed(status: String) {
        assertEquals(status.uppercase(), hike.status.name.lowercase().uppercase())
    }

    @Then("hikers are unable to sign up for this hike")
    fun hikersCannotSignUp() {
        assertFalse(hike.status == HikeStatus.OPEN || hike.status == HikeStatus.FULL)
    }

    @Then("hikers who have already signed up for the hike are unable to cancel their sign-up")
    fun hikersCannotCancelSignUp() {
        val signUp = hike.signUps.first()
        assertFalse(CancelSignUpImpl(hikeFacade, object : seg3102.carhms.domain.notificationsystem.facade.NotificationFacade {
            override fun waitListPromotion(promotedSignUpId: UUID) = Unit
            override fun sendHikeReminder(
                hikerId: UUID,
                email: String,
                hike: Hike,
                trail: Trail,
                forecast: WeatherForecast?
            ) = true
        }).cancelSignUp(hike.id, signUp.id))
    }

    @Then("all hikers who have a confirmed sign-up for the hike receive an email with the hike's date, start time, trail, and starting point")
    fun confirmedHikersReceiveEmail() {
        assertEquals(hike.signUps.size, emailService.messages.size)
        assertTrue(emailService.messages.all { it.second.contains("Pine Trail") })
        assertTrue(emailService.messages.all { it.second.contains("Starting point") })
    }

    @Then("the email includes a warning")
    fun emailIncludesWarning() {
        assertTrue(emailService.messages.all { it.second.contains("Warning") })
    }
}
