package seg3102.carhms.contracts.steps

import seg3102.carhms.contracts.testStubs.HikeFixture
import seg3102.carhms.domain.hikemanagement.valueobjects.Cancellation
import kotlin.test.assertNull
import kotlin.test.assertNotNull
import kotlin.test.assertNotEquals
import kotlin.test.assertFailsWith

import io.cucumber.java.Before
import io.cucumber.java.en.And
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import seg3102.carhms.application.dtos.queries.AddressCreateDto
import seg3102.carhms.application.dtos.queries.CertificationInfoDto
import seg3102.carhms.application.dtos.queries.HikerCreateDto
import seg3102.carhms.application.dtos.queries.HikerInfoDto
import seg3102.carhms.application.dtos.queries.MembershipStatus
import seg3102.carhms.application.dtos.queries.OrganizerLevel
import seg3102.carhms.application.dtos.queries.SkillLevel
import seg3102.carhms.application.dtos.queries.StatusInfoDto
import seg3102.carhms.application.dtos.queries.SignUpHikeDto
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import seg3102.carhms.application.usecases.impl.CancelSignUpImpl
import seg3102.carhms.application.usecases.impl.CloseHikeImpl
import seg3102.carhms.application.usecases.impl.RegisterHikerImpl
import seg3102.carhms.application.usecases.impl.SendHikeReminderImpl
import seg3102.carhms.application.usecases.impl.SignUpForHikeImpl
import seg3102.carhms.application.usecases.impl.UpdateHikerImpl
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
import seg3102.carhms.domain.userauthentication.Role
import seg3102.carhms.domain.userauthentication.entities.UserAccount
import seg3102.carhms.domain.userauthentication.facade.UserAccountFacade
import seg3102.carhms.domain.userauthentication.facade.impl.UserAccountFacadeImpl
import seg3102.carhms.domain.userauthentication.valueobjects.Credentials
import seg3102.carhms.domain.hikemanagement.events.SignUpCreated
import seg3102.carhms.domain.hikemanagement.events.HikeClosed
import seg3102.carhms.domain.hikemanagement.events.SignUpPromoted
import seg3102.carhms.infrastructure.services.HikeDomainEventListener
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Duration
import seg3102.carhms.application.dtos.responses.TrailUsageReportDto
import seg3102.carhms.application.usecases.impl.GenerateTrailUsageReportImpl
import seg3102.carhms.domain.hikemanagement.facade.HikeFacade
import seg3102.carhms.domain.reporting.facade.impl.ReportingFacadeImpl
import java.util.UUID

class StepsDefinition {
    private var usageReport: TrailUsageReportDto? = null
    private var reportTrailId = UUID.randomUUID()
    private var reportStart = LocalDate.of(2026, 11, 1)
    private var reportEnd = LocalDate.of(2026, 11, 30)
    private var reportRecordsBefore = ""
    private var reportDataUnavailable = false

    private lateinit var hikeScenario: HikeFixture
    private lateinit var hikeRepository: HikeRepositoryStub
    private lateinit var trailRepository: TrailRepositoryStub
    private lateinit var hikerRepository: HikerRepositoryStub
    private lateinit var notificationRepository: NotificationRepositoryStub
    private lateinit var weatherForecastRepository: WeatherForecastRepositoryStub
    private lateinit var emailService: EmailServiceStub
    private lateinit var weatherService: WeatherServiceStub
    private lateinit var eventEmitter: EventEmitterStub
    private lateinit var hike: Hike
    private lateinit var hikeFacade: HikeFacadeImpl
    private lateinit var profileFacade: ProfileFacadeImpl
    private lateinit var closeHike: CloseHikeImpl
    private lateinit var registerHiker: RegisterHikerImpl
    private lateinit var sendReminder: SendHikeReminderImpl
    private lateinit var userAccountFacade: UserAccountFacadeImpl
    private lateinit var invitationRepository: InvitationRepositoryStub
    private lateinit var userAccountRepository: UserAccountRepositoryStub
    private lateinit var invitationFactory: InvitationFactoryStub
    private lateinit var signupHikerId: UUID
    private var signup: SignUp? = null
    
    private lateinit var cancelSignUp: CancelSignUpImpl
    private lateinit var signUpForHike: SignUpForHikeImpl
    private lateinit var signUpFactory: SignUpFactoryStub
    private lateinit var currentHikerId: UUID
    private lateinit var currentSignUpId: UUID
    private var firstWaitlistedSignUp: SignUp? = null
    
    private lateinit var updateHiker: UpdateHikerImpl
    private lateinit var testAdminId: UUID
    private lateinit var certInfo: CertificationInfoDto
    private lateinit var statusInfo: StatusInfoDto
    private lateinit var updatedHikerInfo: HikerInfoDto
    
    // hiker create dto fields
    private lateinit var email: String
    private lateinit var invitationCode: String
    private lateinit var password: String
    private lateinit var firstname: String
    private lateinit var lastname: String
    private lateinit var phoneNumber: String
    private lateinit var homeAddress: AddressCreateDto
    private lateinit var dateOfBirth: LocalDate
    private lateinit var emergencyContactName: String
    private lateinit var emergencyContactPhone: String
    private lateinit var skillLevel: SkillLevel
    private lateinit var membershipStatus: MembershipStatus
    private var legalGuardianName: String? = null
    private var newHikerId: UUID? = null
    
    @Before
    fun setUp() {
        hikeRepository = HikeRepositoryStub()
        trailRepository = TrailRepositoryStub()
        hikerRepository = HikerRepositoryStub()
        notificationRepository = NotificationRepositoryStub()
        weatherForecastRepository = WeatherForecastRepositoryStub()
        invitationRepository = InvitationRepositoryStub()
        userAccountRepository = UserAccountRepositoryStub()
        emailService = EmailServiceStub()
        weatherService = WeatherServiceStub()
        invitationFactory = InvitationFactoryStub()
        signUpFactory = SignUpFactoryStub()
        
        
        userAccountFacade = UserAccountFacadeImpl(
            UserAccountFactoryStub(),
            userAccountRepository,
            invitationRepository,
        )

        eventEmitter = EventEmitterStub()
        profileFacade = ProfileFacadeImpl(hikerRepository, HikerFactoryStub(), eventEmitter)
        hikeFacade = HikeFacadeImpl(hikeRepository, eventEmitter, HikeFactoryStub(), signUpFactory)
        hikeScenario = HikeFixture(hikeRepository, eventEmitter, signUpFactory)
        val trailFacade = TrailFacadeImpl(trailRepository)
        registerHiker = RegisterHikerImpl(userAccountFacade, profileFacade)
        updateHiker = UpdateHikerImpl(profileFacade, userAccountFacade)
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
        val hikeDomainEventListener =
            HikeDomainEventListener(hikeFacade, profileFacade, emailService, notificationFacade)
        eventEmitter.eventHandler = { event ->
            when (event) {
                is SignUpCreated -> hikeDomainEventListener.onSignUpCreated(event)
                is SignUpPromoted -> hikeDomainEventListener.onSignUpPromoted(event)
            }
        }
        closeHike = CloseHikeImpl(hikeFacade)
        signUpForHike = SignUpForHikeImpl(hikeFacade, profileFacade)
        sendReminder = SendHikeReminderImpl(
            hikeFacade,
            trailFacade,
            weatherFacade,
            profileFacade,
            notificationFacade
        )
        
        
        
        email = "hiker@example.com"
        invitationCode = "valid-invitation-code"
        password = "Password123!"
        firstname = "Alex"
        lastname = "Hiker"
        phoneNumber = "613-555-0100"
        homeAddress = AddressCreateDto(
            street = "123 Main Street",
            city = "Ottawa",
            province = "Ontario",
            postalCode = "K1A 0A1"
        )
        dateOfBirth = LocalDate.of(1990, 1, 1)
        emergencyContactName = "Sam Hiker"
        emergencyContactPhone = "613-555-0101"
        skillLevel = SkillLevel.BEGINNER
        membershipStatus = MembershipStatus.ACTIVE
        legalGuardianName = null
        
        cancelSignUp = CancelSignUpImpl(hikeFacade)
        firstWaitlistedSignUp = null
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
        hike.processSignUp(hikerId, signUpFactory)
    }

    @Given("the registration deadline for the hike has been reached")
    fun registrationDeadlineReached() {
        hike.schedule = hike.schedule.copy(
            registrationDeadline = LocalDateTime.now().minusMinutes(1)
        )
        hikeRepository.save(hike)
    }

    @Given("at least one hiker has a confirmed sign-up for the scheduled hike")
    fun confirmedHikerExists() {
        if (hike.snapshotSignUps().isEmpty()) {
            val hikerId = UUID.randomUUID()
            hikerRepository.addEmail(hikerId, "hiker@example.com")
            hike.processSignUp(hikerId, signUpFactory)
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
        val storedHike = assertNotNull(hikeRepository.find(hike.id))
        assertEquals(status.uppercase(), storedHike.status.name)
    }

    @Then("the hike closed event is emitted")
    fun hikeClosedEventEmitted() {
        assertEquals(1, eventEmitter.events.filterIsInstance<HikeClosed>().count { it.hikeId == hike.id })
    }

    @Then("hikers are unable to sign up for this hike")
    fun hikersCannotSignUp() {
        val newHikerId = UUID.randomUUID()
        hikerRepository.addEmail(newHikerId, "another-hiker@example.com")
        val signUpsBefore = assertNotNull(hikeRepository.find(hike.id)).snapshotSignUps()

        assertFailsWith<IllegalArgumentException> {
            signUpForHike.signUpForHike(SignUpHikeDto(hike.id.toString(), newHikerId.toString()))
        }

        val storedHike = assertNotNull(hikeRepository.find(hike.id))
        assertEquals(signUpsBefore.map { it.id }, storedHike.snapshotSignUps().map { it.id })
    }

    @Then("hikers who have already signed up for the hike are unable to cancel their sign-up")
    fun hikersCannotCancelSignUp() {
        val signUp = assertNotNull(hikeRepository.find(hike.id)).snapshotSignUps().first()
        val statusBefore = signUp.status
        assertFalse(cancelSignUp.cancelSignUp(hike.id, signUp.id))
        val storedHike = assertNotNull(hikeRepository.find(hike.id))
        assertEquals(statusBefore, storedHike.getSignUpStatus(signUp.id))
    }

    @Then("all hikers who have a confirmed sign-up for the hike receive an email with the hike's date, start time, trail, and starting point")
    fun confirmedHikersReceiveEmail() {
        assertEquals(hike.snapshotSignUps().size, emailService.messages.size)
        assertTrue(emailService.messages.all { it.second.contains("Pine Trail") })
        assertTrue(emailService.messages.all { it.second.contains("Starting point") })
    }

    @Then("the email includes a warning")
    fun emailIncludesWarning() {
        assertTrue(emailService.messages.all { it.second.contains("Warning") })
    }

    @Given("the hiker is signed-in")
    fun hikerIsSignedIn() {
        currentHikerId = UUID.randomUUID()
        hikerRepository.addEmail(currentHikerId, "hiker@example.com")
    }

    @Given("the hike is full")
    fun hikeIsFull() {
        val hikeId = UUID.randomUUID()
        val trailId = UUID.randomUUID()
        hike = Hike(
            id = hikeId,
            creatorId = UUID.randomUUID(),
            trailId = trailId,
            title = "Full Hike",
            description = "Contract hike",
            capacity = 1,
            difficulty = DifficultyLevel.EASY.name,
            schedule = HikeSchedule(
                startDate = LocalDateTime.now().plusDays(2),
                duration = Duration.ofHours(2),
                registrationDeadline = LocalDateTime.now().plusDays(1)
            ),
            meetingPoint = MeetingPoint(45.4, -75.7),
            status = HikeStatus.FULL
        )
        hikeRepository.save(hike)
    }

    @Given("the hike is open")
    fun hikeIsOpen() {
        val hikeId = UUID.randomUUID()
        val trailId = UUID.randomUUID()
        hike = Hike(
            id = hikeId,
            creatorId = UUID.randomUUID(),
            trailId = trailId,
            title = "Open Hike",
            description = "Contract hike",
            capacity = 5,
            difficulty = DifficultyLevel.EASY.name,
            schedule = HikeSchedule(
                startDate = LocalDateTime.now().plusDays(2),
                duration = Duration.ofHours(2),
                registrationDeadline = LocalDateTime.now().plusDays(1)
            ),
            meetingPoint = MeetingPoint(45.4, -75.7),
            status = HikeStatus.OPEN
        )
        hikeRepository.save(hike)
    }

    @Given("the registration deadline has not passed")
    fun registrationDeadlineNotPassed() {
        assertTrue(hike.schedule.registrationDeadline.isAfter(LocalDateTime.now()))
    }

    @Given("the hiker's sign-up status is confirmed")
    fun hikerSignUpConfirmed() {
        val signUp = hike.processSignUp(currentHikerId, signUpFactory)
        currentSignUpId = signUp.id
        hike.updateStatusFull()
        hikeRepository.save(hike)
    }

    @Given("the hiker's sign-up status is waitlisted")
    fun hikerSignUpWaitlisted() {
        if (hike.snapshotSignUps().none { it.status == SignUpStatus.CONFIRMED }) {
            val confirmedHikerId = UUID.randomUUID()
            hikerRepository.addEmail(confirmedHikerId, "confirmed@example.com")
            hike.processSignUp(confirmedHikerId, signUpFactory)
        }
        val signUp = hike.processSignUp(currentHikerId, signUpFactory)
        currentSignUpId = signUp.id
        hike.status = HikeStatus.FULL
        hikeRepository.save(hike)
    }

    @Given("there is a waitlisted hiker")
    fun thereIsAWaitlistedHiker() {
        val waitlistedHikerId = UUID.randomUUID()
        hikerRepository.addEmail(waitlistedHikerId, "waitlisted@example.com")
        val waitlistedSignUp = hike.processSignUp(waitlistedHikerId, signUpFactory)
        firstWaitlistedSignUp = waitlistedSignUp
        hikeRepository.save(hike)
    }

    @Given("there is no waitlisted hiker")
    fun thereIsNoWaitlistedHiker() {
        assertTrue(hike.snapshotSignUps().none { it.status == SignUpStatus.WAITLISTED })
    }

    @When("the application command cancelSignup is invoked")
    fun invokeCancelSignup() {
        val result = cancelSignUp.cancelSignUp(hike.id, currentSignUpId)
        assertTrue(result)
    }

    @Then("the hiker's sign-up status is changed to cancelled")
    fun hikerSignUpStatusCancelled() {
        assertEquals(SignUpStatus.CANCELLED, hike.getSignUpStatus(currentSignUpId))
    }

    @Then("the first waitlisted hiker's sign-up status is changed to confirmed")
    fun firstWaitlistedHikerConfirmed() {
        assertNotNull(firstWaitlistedSignUp)
        assertEquals(SignUpStatus.CONFIRMED, hike.getSignUpStatus(firstWaitlistedSignUp!!.id))
        val promotedSignUp = requireNotNull(firstWaitlistedSignUp)
        assertTrue(eventEmitter.events.filterIsInstance<SignUpPromoted>().any {
            it.hikeId == hike.id &&
                it.signUpId == promotedSignUp.id &&
                it.hikerId == promotedSignUp.hikerId
        })
        assertTrue(emailService.messages.any {
            it.first == "waitlisted@example.com" && it.second.contains("Waitlist Promotion")
        })
    }

    @Then("the hike status is changed to open")
    fun hikeStatusChangedToOpen() {
        assertEquals(HikeStatus.OPEN, hike.status)
    }

    @Given("a signed-in approved hiking organizer")
    fun organizer() {
        assertNotNull(hikeScenario.qualification)
    }

    @Given("complete hike information for an NCC trail where hiking is permitted")
    fun complete() {
        assertTrue(hikeScenario.trail!!.hikingPermitted)
    }

    @Given("the hike date is within the trail's open season")
    fun season() {
        assertEquals("January", hikeScenario.trail!!.openSeason.startMonth)
    }

    @Given("the registration deadline is no more than two weeks before the hike date")
    fun deadline() {
        assertTrue(hikeScenario.info.registrationDeadline >= hikeScenario.info.startDate.atTime(hikeScenario.info.startTime).minusWeeks(2))
    }

    @Given("the organizer's certification is valid on the hike date")
    fun certification() {
        assertTrue(hikeScenario.qualification!!.expiryDate >= hikeScenario.info.startDate)
    }

    @Given("the organizer's level is at least the trail's difficulty")
    fun level() {
        assertTrue(hikeScenario.qualification!!.level.ordinal >= hikeScenario.trail!!.difficulty.ordinal)
    }

    @Given("the hike information is incomplete or violates the trail, season, or deadline requirements")
    fun invalid() {
        hikeScenario.info = hikeScenario.info.copy(title = "")
    }

    @Given("the organizer's certification expires before the hike date or their level is below the trail's difficulty")
    fun expired() {
        hikeScenario.qualification = hikeScenario.qualification!!.copy(expiryDate = hikeScenario.info.startDate.minusDays(1))
    }

    @Given("valid hike information")
    fun valid() {
        assertTrue(hikeScenario.info.capacity > 0)
    }

    @Given("the NCC service is unavailable")
    fun nccUnavailable() {
        hikeScenario.refreshCachedTrail(null)
    }

    @Given("previously obtained NCC trail data is sufficient for validation")
    fun cache() {
        assertEquals(hikeScenario.info.trailId, hikeScenario.trail?.id)
    }

    @When("the application command createHike is invoked")
    fun create() {
        hikeScenario.invokeCreate()
    }

    @Then("a new hike is created with a unique identifier")
    fun unique() {
        assertNull(hikeScenario.error)
        assertNotNull(hikeScenario.createdId)
        assertEquals(1, hikeScenario.stored.size)
        assertEquals(hikeScenario.createdId, hikeScenario.emitted.single().hikeId)
        assertEquals("HikeCreated", hikeScenario.emitted.single().type)
    }

    @Then("the hike is initialized from the hike information")
    fun initialized() {
        val h = hikeScenario.stored.getValue(hikeScenario.createdId!!)
        assertEquals(hikeScenario.info.title, h.title)
        assertEquals(hikeScenario.info.description, h.description)
        assertEquals(hikeScenario.info.trailId, h.trailId)
        assertEquals(hikeScenario.info.capacity, h.capacity)
        assertEquals(hikeScenario.info.startDate.atTime(hikeScenario.info.startTime), h.schedule.startDate)
        assertEquals(hikeScenario.info.expectedDuration, h.schedule.duration)
        assertEquals(hikeScenario.info.registrationDeadline, h.schedule.registrationDeadline)
    }

    @Then("the hike's difficulty and meeting point come from the trail")
    fun trailSnapshot() {
        val h = hikeScenario.stored.getValue(hikeScenario.createdId!!)
        assertEquals(hikeScenario.trail!!.difficulty.name, h.difficulty)
        assertEquals(hikeScenario.trail!!.trailRoute.startingLatitude, h.meetingPoint.latitude)
        assertEquals(hikeScenario.trail!!.trailRoute.startingLongitude, h.meetingPoint.longitude)
    }

    @Then("the hike status is set to open")
    fun open() {
        assertNull(hikeScenario.error)
        assertEquals(HikeStatus.OPEN, hikeScenario.stored.getValue(hikeScenario.createdId!!).status)
    }

    @Then("the organizer is recorded as the creator")
    fun creator() {
        assertEquals(hikeScenario.organizer, hikeScenario.stored.getValue(hikeScenario.createdId!!).creatorId)
    }

    @Then("the system reports a validation error")
    fun validationError() {
        assertTrue(hikeScenario.error is IllegalArgumentException)
    }

    @Then("no hike is created")
    fun noCreate() {
        assertTrue(hikeScenario.stored.isEmpty())
        assertTrue(hikeScenario.emitted.isEmpty())
    }

    @Then("the system rejects the request")
    fun rejected() {
        assertNotNull(hikeScenario.error)
    }

    @Then("the hike is created using the previously obtained trail data")
    fun cachedCreated() {
        assertEquals(hikeScenario.info.trailId, hikeScenario.lastCacheLookup)
        unique()
        trailSnapshot()
    }

    @Given("a signed-in organizer of an existing hike")
    fun owningOrganizer() {
        hikeScenario.existing()
    }

    @Given("the hike has not started and is not already cancelled")
    fun notStarted() {
        assertTrue(hikeScenario.hike.schedule.startDate > hikeScenario.now)
        assertNotEquals(HikeStatus.CANCELLED, hikeScenario.hike.status)
    }

    @Given("a cancellation reason is provided")
    fun reason() {
        assertTrue(hikeScenario.reason.isNotBlank())
    }

    @Given("a signed-in administrator")
    fun admin() {
        hikeScenario.actor = UUID.randomUUID()
        hikeScenario.administrator = true
    }

    @Given("an existing hike whose registration deadline has passed")
    fun deadlinePassed() {
        hikeScenario.existing(closed = true)
    }

    @Given("the hike is closed and has not started")
    fun closed() {
        assertEquals(HikeStatus.CLOSED, hikeScenario.hike.status)
        assertTrue(hikeScenario.hike.schedule.startDate > hikeScenario.now)
    }

    @Given("a signed-in user who is neither the hike's organizer nor an administrator")
    fun stranger() {
        hikeScenario.actor = UUID.randomUUID()
    }

    @Given("an existing hike")
    fun existing() {
        hikeScenario.existing()
    }

    @Given("an existing hike that has already started")
    fun started() {
        hikeScenario.existing(started = true)
    }

    @Given("an existing hike that has not started and is not already cancelled")
    fun future() {
        hikeScenario.existing()
    }

    @Given("email delivery is unavailable")
    fun noEmail() {
        hikeScenario.emailAvailable = false
    }

    @When("the application command cancelHike is invoked")
    fun cancel() {
        hikeScenario.invokeCancel()
    }

    @Then("the hike status is changed to cancelled")
    fun cancelled() {
        assertNull(hikeScenario.error)
        assertEquals(HikeStatus.CANCELLED, hikeScenario.hike.status)
        assertEquals(1, hikeScenario.emitted.count { it.type == "HikeCancelled" })
    }

    @Then("all confirmed and waitlisted sign-ups are changed to cancelled")
    fun signupsCancelled() {
        val signUps = hikeScenario.hike.snapshotSignUps()
        assertEquals(2, signUps.size)
        assertTrue(signUps.all { it.status == SignUpStatus.CANCELLED })
        assertEquals(2, hikeScenario.emitted.count { it.type == "SignUpCancelled" })
    }

    @Then("the cancelling user and reason are recorded")
    fun recorded() {
        assertEquals(Cancellation(hikeScenario.actor, hikeScenario.reason, hikeScenario.now), hikeScenario.hike.cancellation)
    }

    @Then("affected hikers are notified by email with the reason")
    fun notified() {
        assertEquals(hikeScenario.hike.snapshotSignUps().map { it.hikerId }.toSet(), hikeScenario.sent.map { it.hikerId }.toSet())
        assertTrue(hikeScenario.sent.all { it.reason == hikeScenario.reason && it.hikeId == hikeScenario.hike.id })
    }

    @Then("access is denied")
    fun denied() {
        assertTrue(hikeScenario.error is IllegalStateException)
    }

    @Then("the hike and its sign-ups remain unchanged")
    fun unchanged() {
        assertEquals(HikeStatus.FULL, hikeScenario.hike.status)
        assertEquals(listOf(SignUpStatus.CONFIRMED, SignUpStatus.WAITLISTED), hikeScenario.hike.snapshotSignUps().map { it.status })
        assertNull(hikeScenario.hike.cancellation)
        assertTrue(hikeScenario.emitted.isEmpty())
        assertTrue(hikeScenario.sent.isEmpty())
    }

    @Then("the system rejects the cancellation")
    fun cancelRejected() {
        assertNotNull(hikeScenario.error)
    }

    @Then("the hike and its confirmed and waitlisted sign-ups are cancelled")
    fun allCancelled() {
        cancelled()
        signupsCancelled()
    }

    @Then("failed notifications are retained for retry")
    fun retries() {
        assertTrue(hikeScenario.sent.isEmpty())
        assertEquals(hikeScenario.hike.snapshotSignUps().map { it.hikerId }.toSet(), hikeScenario.pending.map { it.hikerId }.toSet())
        assertTrue(hikeScenario.pending.all { it.reason == hikeScenario.reason && it.hikeId == hikeScenario.hike.id })
    }
    
    @Given("a visitor")
    fun aVisitor() = Unit
    
    @Given("a valid invitation code")
    fun validInvitationCode() {
        invitationCode = "valid-invitation-code"
        invitationRepository.add(invitationFactory.createInvitation(invitationCode))
    }
    
    @Given("an invitation code that has already been used")
    fun usedInvitationCode() {
        invitationCode = "used-invitation-code"
        val invitation = invitationFactory.createInvitation(invitationCode)
        invitation.deactivate()
        invitationRepository.add(invitation)
    }

    @Given("the visitor is under 18 years old")
    fun visitorAgeUnder18() {
        dateOfBirth = LocalDate.now().minusYears(15)
    }
    
    @Given("the visitor is 18 years old or older")
    fun visitorAge18OrOlder() {
        dateOfBirth = LocalDate.now().minusYears(25)
    }
    
    @When("the application command registerHiker is invoked with the invitation code, the hiker information, and the legal guardian's name and accepted waiver")
    fun registerMinor() {
        var hikerInfo = HikerCreateDto(
            email,
            invitationCode,
            password,
            firstname,
            lastname,
            phoneNumber,
            homeAddress,
            dateOfBirth,
            emergencyContactName,
            emergencyContactPhone,
            skillLevel,
            membershipStatus,
            "Jane Guardian"
        )
        
        newHikerId = registerHiker.registerHiker(hikerInfo)
    }
    
    @When("the application command registerHiker is invoked with the invitation code, the hiker information, and the accepted liability waiver")
    fun registerAdult() {
        var hikerInfo = HikerCreateDto(
            email,
            invitationCode,
            password,
            firstname,
            lastname,
            phoneNumber,
            homeAddress,
            dateOfBirth,
            emergencyContactName,
            emergencyContactPhone,
            skillLevel,
            membershipStatus,
            null
        )
        
        newHikerId = registerHiker.registerHiker(hikerInfo)
    }
    
    
    @Then("a new user is created")
    fun userCreated() {
            assertNotNull(userAccountRepository.findByEmail(email))
    }

    
    @Then("no user is created")
    fun noUserCreated() {
        assertNull(userAccountRepository.findByEmail(email))
    }

    @Then("no hiker is created")
    fun noHikerCreated() {
        assertNull(newHikerId)
    }

    @Then("a new hiker is created with an active membership")
    fun hikerCreatedWithActiveMembership() {
        val hikerId = assertNotNull(newHikerId)
        val hiker = assertNotNull(hikerRepository.find(hikerId))
        assertEquals(MembershipStatus.ACTIVE, hiker.membershipStatus)
    }
    
    @Then("the legal guardian's name is recorded")
    fun legalGuardianNameRecorded() {
        val hikerId = assertNotNull(newHikerId)
        val hiker = assertNotNull(hikerRepository.find(hikerId))
        assertEquals("Jane Guardian", hiker.legalGuardianName)
    }
        
    @Given("the user is a signed-in hiker with an active membership")
    fun signedInActiveHiker() {
        signupHikerId = UUID.randomUUID()
        hikerRepository.addEmail(signupHikerId, "signup@example.com")
    }

    @Given("the selected hike is open")
    fun selectedHikeIsOpen() {
        hike = Hike(
            id = UUID.randomUUID(),
            creatorId = UUID.randomUUID(),
            trailId = UUID.randomUUID(),
            title = "Contract sign-up hike",
            description = "A hike for the sign-up contract",
            capacity = 1,
            difficulty = DifficultyLevel.MODERATE.name,
            schedule = HikeSchedule(
                startDate = LocalDateTime.now().plusDays(7),
                duration = Duration.ofHours(2),
                registrationDeadline = LocalDateTime.now().plusDays(2)
            ),
            meetingPoint = MeetingPoint(45.4, -75.7),
            status = HikeStatus.OPEN
        )
        hikeRepository.save(hike)
    }

    @Given("the difficulty of the hike is no more than one level above the hiker's skill level")
    fun hikeDifficultyIsEligible() {
        assertTrue(DifficultyLevel.valueOf(hike.difficulty).ordinal <= DifficultyLevel.MODERATE.ordinal + 1)
    }

    @Given("the selected hike has at least one spot available")
    fun hikeHasAvailableSpot() {
        assertTrue(hike.remainingSpots > 0)
    }

    @Given("the selected hike is already full")
    fun selectedHikeIsFull() {
        val otherHikerId = UUID.randomUUID()
        hikerRepository.addEmail(otherHikerId, "other@example.com")
        hike.processSignUp(otherHikerId, signUpFactory)
        hikeRepository.save(hike)
        assertEquals(HikeStatus.FULL, hike.status)
    }

    @When("the hiker selects the eligible open hike and confirms the sign-up")
    fun confirmSignUp() {
        val result = signUpForHike.signUpForHike(
            SignUpHikeDto(hike.id.toString(), signupHikerId.toString())
        )
        signup = hike.snapshotSignUps().find { it.id.toString() == result.signUpId }
            ?: error("Application command did not create the sign-up")
    }

    @Then("a sign-up record is created and associated with the hiker")
    fun signupCreatedForHiker() {
        val createdSignup = requireNotNull(signup)
        assertEquals(signupHikerId, createdSignup.hikerId)
        assertNotEquals(UUID(0, 0), createdSignup.id)
        val signUps = hike.snapshotSignUps()
        assertTrue(signUps.any { it.id == createdSignup.id })
        assertEquals(createdSignup.id, signUps.single { it.hikerId == signupHikerId }.id)
        assertEquals(signUps.size, signUps.map { it.id }.toSet().size)
        assertEquals(1, hikeRepository.find(hike.id)?.snapshotSignUps()?.count { it.id == createdSignup.id })
        assertTrue(eventEmitter.events.isNotEmpty())
    }

    @Then("the sign-up status is set to {word}")
    fun signupStatusIs(status: String) {
        assertEquals(SignUpStatus.valueOf(status.uppercase()), requireNotNull(signup).status)
        assertTrue(eventEmitter.events.filterIsInstance<SignUpCreated>().any {
            it.signUpId == requireNotNull(signup).id && it.status == requireNotNull(signup).status
        })
    }

    @Then("the system emails the hiker their confirmation")
    fun hikerReceivesConfirmation() {
        assertEquals("signup@example.com", emailService.messages.single().first)
        assertTrue(emailService.messages.single().second.contains("confirmed"))
    }

    @Then("if this sign-up takes the final available spot, the hike status changes to full")
    fun finalSpotMakesHikeFull() {
        assertEquals(HikeStatus.FULL, hike.status)
    }

    @Then("the system emails the hiker their waitlist position")
    fun hikerReceivesWaitlistPosition() {
        assertEquals("signup@example.com", emailService.messages.single().first)
        assertTrue(emailService.messages.single().second.contains("waitlist position: 1"))
    }

    @Given("the administrator is signed-in")
    fun administratorIsSignedIn() {
        testAdminId = UUID.randomUUID()
        userAccountRepository.add(UserAccount(testAdminId, Role.ADMINISTRATOR, Credentials("admin@example.com", "Password123!")))
    }

    @Given("there is an existing hiker")
    fun thereIsAnExistingHiker() = hikerIsSignedIn()

    @When("the application command recordLeaderCertification is invoked")
    fun invokeRecordLeaderCertification() {
        certInfo = CertificationInfoDto("CERT-9876", dateOfBirth, dateOfBirth.plusYears(1), OrganizerLevel.MODERATE)
        assertTrue(updateHiker.recordLeaderCertification(testAdminId, currentHikerId, certInfo))
    }

    @Then("a new leader certification is created")
    fun leaderCertificationCreated() {
        assertNotNull(hikerRepository.find(currentHikerId)?.certification)
    }

    @Then("the leader certification is initialized from the certification information")
    fun leaderCertificationInitialized() {
        val cert = assertNotNull(hikerRepository.find(currentHikerId)?.certification)
        assertEquals(certInfo.certificateNumber, cert.certificateNumber)
        assertEquals(certInfo.issueDate, cert.issueDate)
        assertEquals(certInfo.expiryDate, cert.expiryDate)
        assertEquals(certInfo.organizerLevel, cert.organizerLevel)
    }

    @Then("the leader certification is set as the hiker's certification")
    fun leaderCertificationSetAsHikerCertification() {
        val cert = assertNotNull(hikerRepository.find(currentHikerId)?.certification)
        assertEquals(certInfo.certificateNumber, cert.certificateNumber)
    }

    @Then("the hiker's organizer level is set from the certification information")
    fun hikerOrganizerLevelSet() {
        assertEquals(certInfo.organizerLevel, hikerRepository.find(currentHikerId)?.organizerLevel)
    }

    @When("the application command updateMembershipStatus is invoked")
    fun invokeUpdateMembershipStatus() {
        statusInfo = StatusInfoDto(MembershipStatus.SUSPENDED)
        assertTrue(updateHiker.updateMembershipStatus(testAdminId, currentHikerId, statusInfo))
    }

    @Then("the hiker's membership status is updated from the status information")
    fun hikerMembershipStatusUpdated() {
        assertEquals(statusInfo.status, hikerRepository.find(currentHikerId)?.membershipStatus)
    }

    @When("the application command updatePersonalInformation is invoked")
    fun invokeUpdatePersonalInformation() {
        updatedHikerInfo = HikerInfoDto(
            emailAddress = "updated.hiker@example.com",
            firstName = "UpdatedFirst",
            lastName = "UpdatedLast",
            phoneNum = "613-555-0199",
            homeAddress = AddressCreateDto(
                street = "456 Trail Way",
                city = "Gatineau",
                province = "QC",
                postalCode = "J8X 1A2"
            ),
            dateOfBirth = LocalDate.of(1992, 5, 15),
            emergencyContactName = "Updated Contact",
            emergencyContactNum = "613-555-0188",
            skillLevel = SkillLevel.INTERMEDIATE
        )
        assertTrue(updateHiker.updateHiker(currentHikerId, updatedHikerInfo))
    }

    @Then("the hiker's data is updated from the hiker information")
    fun hikerDataUpdated() {
        val hiker = assertNotNull(hikerRepository.find(currentHikerId))
        assertEquals(updatedHikerInfo.emailAddress, hiker.email)
        assertEquals(updatedHikerInfo.firstName, hiker.firstName)
        assertEquals(updatedHikerInfo.lastName, hiker.lastName)
        assertEquals(updatedHikerInfo.phoneNum, hiker.phoneNumber)
        assertEquals(updatedHikerInfo.homeAddress.street, hiker.homeAddress.street)
        assertEquals(updatedHikerInfo.homeAddress.city, hiker.homeAddress.city)
        assertEquals(updatedHikerInfo.homeAddress.province, hiker.homeAddress.province)
        assertEquals(updatedHikerInfo.homeAddress.postalCode, hiker.homeAddress.postalCode)
        assertEquals(updatedHikerInfo.dateOfBirth, hiker.dateOfBirth)
        assertEquals(updatedHikerInfo.emergencyContactName, hiker.emergencyContact.name)
        assertEquals(updatedHikerInfo.emergencyContactNum, hiker.emergencyContact.phoneNumber)
        assertEquals(updatedHikerInfo.skillLevel, hiker.skillLevel)
    }
    @Given("an existing trail")
    fun reportTrail() {
        val trail = hikeScenario.trail!!
        trailRepository.save(trail)
        reportTrailId = trail.id
    }

    @Given("a valid reporting period with a start date and end date")
    fun reportPeriod() {
        reportStart = LocalDate.of(2026, 11, 1)
        reportEnd = LocalDate.of(2026, 11, 30)
    }

    @Given("an existing trail and a valid reporting period")
    fun reportTrailAndPeriod() { reportTrail(); reportPeriod() }

    @Given("hikes exist on the trail during the reporting period")
    fun reportHikes() {
        val participant = UUID.randomUUID()
        fun add(day: LocalDate, state: HikeStatus, statuses: List<SignUpStatus>, trailId: UUID = reportTrailId) {
            val start = day.atTime(23, 59)
            val hike = Hike(UUID.randomUUID(), hikeScenario.organizer, trailId, "Report hike", "Contract",
                10, "MODERATE", HikeSchedule(start, Duration.ofHours(2), start.minusDays(1)),
                MeetingPoint(45.5, -75.9), state,
                statuses.mapIndexed { index, status ->
                    SignUp(UUID.randomUUID(), if (index == 0) participant else UUID.randomUUID(), start.minusDays(2), status)
                }.toMutableList())
            hikeRepository.save(hike)
        }
        add(reportStart, HikeStatus.CLOSED, listOf(SignUpStatus.CONFIRMED, SignUpStatus.CONFIRMED,
            SignUpStatus.WAITLISTED, SignUpStatus.CANCELLED))
        add(reportEnd, HikeStatus.CLOSED, listOf(SignUpStatus.CONFIRMED))
        add(reportStart.plusDays(1), HikeStatus.CANCELLED, listOf(SignUpStatus.CANCELLED))
        add(reportStart.minusDays(1), HikeStatus.CLOSED, listOf(SignUpStatus.CONFIRMED))
        add(reportEnd.plusDays(1), HikeStatus.OPEN, listOf(SignUpStatus.CONFIRMED))
        add(reportStart, HikeStatus.CLOSED, listOf(SignUpStatus.CONFIRMED), UUID.randomUUID())
    }

    @Given("no hikes exist on the trail during the reporting period")
    fun noReportHikes() { assertTrue(hikeRepository.findAll().isEmpty()) }

    @Given("the start date is after the end date")
    fun invalidReportDates() { reportStart = reportEnd.plusDays(1) }

    @Given("a signed-in hiker without administrator privileges")
    fun reportNonAdministrator() { hikeScenario.administrator = false }

    @Given("the selected reporting trail does not exist")
    fun missingReportTrail() { reportTrailId = UUID.randomUUID() }

    @Given("the reporting data cannot be retrieved")
    fun unavailableReportData() { reportDataUnavailable = true }

    @When("the application command generateTrailUsageReport is invoked")
    fun generateUsageReport() {
        reportRecordsBefore = reportRecords()
        val facade = object : HikeFacade by hikeScenario.facade {
            override fun getAllHikes(): List<Hike> {
                if (reportDataUnavailable) throw IllegalStateException("Reporting store unavailable")
                return hikeScenario.facade.getAllHikes()
            }
        }
        val command = GenerateTrailUsageReportImpl(
            facade, TrailFacadeImpl(trailRepository),
            ReportingFacadeImpl(), hikeScenario.access, hikeScenario.clock)
        try {
            usageReport = command.generateTrailUsageReport(hikeScenario.actor, reportTrailId, reportStart, reportEnd)
        } catch (exception: Exception) { hikeScenario.error = exception }
    }

    @Then("a report is displayed for the selected trail and period")
    fun reportDisplayed() {
        assertNull(hikeScenario.error)
        val report = assertNotNull(usageReport)
        assertEquals(reportTrailId, report.trailId)
        assertEquals(reportStart, report.startDate)
        assertEquals(reportEnd, report.endDate)
        assertEquals(hikeScenario.trail!!.name, report.trailName)
    }

    @Then("the report shows the number of hikes, participants, and cancelled hikes")
    fun reportStatistics() {
        val report = assertNotNull(usageReport)
        assertEquals(2, report.numHikes)
        assertEquals(3, report.numParticipants)
        assertEquals(1, report.numCancelledHikes)
    }

    @Then("no stored records are changed")
    fun reportReadOnly() {
        assertEquals(reportRecordsBefore, reportRecords())
        assertTrue(eventEmitter.events.isEmpty())
    }

    @Then("the report shows zero hikes, zero participants, and zero cancelled hikes")
    fun emptyUsageReport() {
        assertNull(hikeScenario.error)
        val report = assertNotNull(usageReport)
        assertEquals(0, report.numHikes)
        assertEquals(0, report.numParticipants)
        assertEquals(0, report.numCancelledHikes)
    }

    @Then("the system requests corrected dates")
    fun reportDatesRejected() { assertTrue(hikeScenario.error is IllegalArgumentException) }

    @Then("the system requests an existing reporting trail")
    fun reportTrailRejected() { assertTrue(hikeScenario.error is IllegalArgumentException) }

    @Then("a reporting error is returned instead of partial totals")
    fun reportUnavailable() { assertNotNull(hikeScenario.error) }

    @Then("no report is generated")
    fun noUsageReport() { assertNull(usageReport) }

    private fun reportRecords(): String = hikeRepository.findAll().joinToString { hike ->
        listOf(hike.id, hike.trailId, hike.title, hike.description, hike.schedule, hike.status,
            hike.cancellation, hike.snapshotSignUps().map { listOf(it.id, it.hikerId, it.status, it.joinedAt) }).toString()
    }
}
