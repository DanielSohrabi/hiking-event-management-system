package seg3102.carhms.application.services

import seg3102.carhms.domain.trail.entities.Trail
import seg3102.carhms.application.dtos.queries.OrganizerLevel
import java.time.LocalDate
import java.util.UUID

interface HikeAccessService {
    fun requireSignedIn(userId: UUID)
    fun isAdministrator(userId: UUID): Boolean
    fun organizerQualification(userId: UUID): OrganizerQualification?
}
data class OrganizerQualification(val issueDate: LocalDate, val expiryDate: LocalDate, val level: OrganizerLevel) {
    init { require(issueDate <= expiryDate) }
}
/** Returns locally cached, sufficiently complete NCC trail data; null means creation must be deferred. */
interface CachedTrailService { fun findById(id: UUID): Trail? }
data class CancellationNotice(val hikeId: UUID, val hikerId: UUID, val reason: String)
/** Returns false when delivery fails, so the caller can retain the notice for retry. */
interface HikeEmailService { fun sendCancellation(hikeId: UUID, hikerId: UUID, reason: String): Boolean }
interface FailedHikeNotificationStore { fun retainForRetry(notice: CancellationNotice) }
