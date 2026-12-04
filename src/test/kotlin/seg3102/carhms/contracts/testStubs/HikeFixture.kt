package seg3102.carhms.contracts.testStubs

import seg3102.carhms.application.dtos.queries.HikeCreateDto
import seg3102.carhms.application.services.*
import seg3102.carhms.application.usecases.impl.*
import seg3102.carhms.domain.hikemanagement.entities.*
import seg3102.carhms.domain.hikemanagement.valueobjects.*
import seg3102.carhms.application.dtos.queries.OrganizerLevel
import seg3102.carhms.domain.hikemanagement.events.HikeEvent
import seg3102.carhms.domain.hikemanagement.facade.impl.HikeFacadeImpl
import seg3102.carhms.contracts.testStubs.factories.HikeFactoryStub
import seg3102.carhms.contracts.testStubs.factories.SignUpFactoryStub
import seg3102.carhms.contracts.testStubs.repositories.HikeRepositoryStub
import seg3102.carhms.contracts.testStubs.services.EventEmitterStub
import seg3102.carhms.domain.trail.entities.*
import seg3102.carhms.domain.trail.valueobjects.*
import java.time.*
import java.util.UUID

/** In-memory test doubles only. Production adapters belong to the next deliverable. */
class HikeFixture(
    val repository: HikeRepositoryStub = HikeRepositoryStub(),
    val emitter: EventEmitterStub = EventEmitterStub(),
    val signUpFactory: SignUpFactoryStub = SignUpFactoryStub()
) {
    val facade: HikeFacadeImpl = HikeFacadeImpl(repository, emitter, HikeFactoryStub(), signUpFactory)
    val clock: Clock = Clock.fixed(Instant.parse("2026-11-06T12:00:00Z"), ZoneOffset.UTC)
    val now: LocalDateTime = LocalDateTime.now(clock)
    val organizer: UUID = UUID.randomUUID()
    var actor: UUID = organizer
    var signedIn = true
    var administrator = false
    var qualification: OrganizerQualification? = OrganizerQualification(LocalDate.of(2026, 1, 1), LocalDate.of(2027, 1, 1), OrganizerLevel.EXPERT)
    var trail: Trail? = Trail(UUID.randomUUID(), "Pine", "Walking", "Gravel", DifficultyLevel.MODERATE,
        true, true, OpenSeason(Season.YEAR, "January", "December"), TrailLocation("Gatineau", "Park"), TrailRoute(45.5, -75.9, "route"))
    var info = HikeCreateDto("Forest hike", "A guided hike", trail!!.id, LocalDate.of(2026, 11, 20), LocalTime.NOON,
        Duration.ofHours(2), LocalDateTime.of(2026, 11, 19, 12, 0), 1)
    val stored get() = repository.findByDateAsc(null).orEmpty().associateBy { it.id }
    val factory = HikeFactoryStub()
    val emitted get() = emitter.events.filterIsInstance<HikeEvent>()
    val sent = mutableListOf<CancellationNotice>()
    val pending = mutableListOf<CancellationNotice>()
    var emailAvailable = true
    val access = object : HikeAccessService {
        override fun requireSignedIn(userId: UUID) { check(signedIn && userId == actor) { "Access denied" } }
        override fun isAdministrator(userId: UUID) = administrator && userId == actor
        override fun organizerQualification(userId: UUID) = if (userId == organizer) qualification else null
    }
    // A refresh may fail while the previously retrieved trail is still cached.
    fun refreshCachedTrail(latest: Trail?) {
        if (latest != null) trail = latest
    }
    var lastCacheLookup: UUID? = null
    val cache = object : CachedTrailService {
        override fun findById(id: UUID): Trail? {
            lastCacheLookup = id
            return trail?.takeIf { it.id == id }
        }
    }
    val emails = object : HikeEmailService {
        override fun sendCancellation(hikeId: UUID, hikerId: UUID, reason: String): Boolean {
            if (emailAvailable) sent.add(CancellationNotice(hikeId, hikerId, reason))
            return emailAvailable
        }
    }
    val retries = object : FailedHikeNotificationStore { override fun retainForRetry(notice: CancellationNotice) { pending.add(notice) } }
    val create = CreateHikeImpl(facade, access, cache, clock)
    val cancel = CancelHikeImpl(facade, access, emails, retries, clock)
    lateinit var hike: Hike
    var reason = "Unsafe weather"
    var error: Exception? = null
    var createdId: UUID? = null

    fun existing(started: Boolean = false, closed: Boolean = false): Hike {
        val start = if (started) now.minusHours(1) else now.plusDays(4)
        val deadline = if (started || closed) now.minusDays(1) else now.plusDays(3)
        hike = factory.create(HikeSpecification(organizer, trail!!.id, "Existing hike", "Test hike",
            HikeSchedule(start, Duration.ofHours(2), deadline), 1, "MODERATE", MeetingPoint(45.5, -75.9)))
        val joined = deadline.minusDays(1)
        hike.processSignUp(UUID.randomUUID(), signUpFactory, joined)
        hike.processSignUp(UUID.randomUUID(), signUpFactory, joined.plusMinutes(1))
        if (closed) hike.closeHike()
        repository.save(hike)
        return hike
    }
    fun invokeCreate() { try { createdId = create.createHike(actor, info) } catch (e: Exception) { error = e } }
    fun invokeCancel() { try { cancel.cancelHike(actor, hike.id, reason) } catch (e: Exception) { error = e } }
}
