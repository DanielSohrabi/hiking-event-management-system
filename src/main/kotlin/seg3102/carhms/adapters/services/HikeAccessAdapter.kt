package seg3102.carhms.adapters.services

import org.springframework.stereotype.Component
import seg3102.carhms.application.services.HikeAccessService
import seg3102.carhms.application.services.OrganizerQualification
import seg3102.carhms.domain.userauthentication.Role
import seg3102.carhms.infrastructure.jpa.dao.HikerJpaRepository
import seg3102.carhms.infrastructure.jpa.dao.UserJpaRepository
import java.util.UUID

@Component
class HikeAccessAdapter(private val users: UserJpaRepository, private val hikers: HikerJpaRepository) : HikeAccessService {
    override fun requireSignedIn(userId: UUID) {
        check(users.findById(userId).orElse(null)?.enabled == true) { "Active account required" }
    }

    override fun isAdministrator(userId: UUID): Boolean =
        users.findById(userId).orElse(null)?.role == Role.ADMINISTRATOR

    override fun organizerQualification(userId: UUID): OrganizerQualification? {
        if (users.findById(userId).orElse(null)?.role != Role.HIKER) return null
        val profile = hikers.findByUserAccountId(userId) ?: return null
        return OrganizerQualification(
            profile.certIssueDate ?: return null,
            profile.certExpiryDate ?: return null,
            profile.organizerLevel ?: return null,
        )
    }
}
