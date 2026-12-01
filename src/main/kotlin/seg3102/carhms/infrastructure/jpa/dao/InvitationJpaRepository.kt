package seg3102.carhms.infrastructure.jpa.dao

import org.springframework.data.repository.CrudRepository
import seg3102.carhms.infrastructure.jpa.entities.InvitationJpaEntity
import java.util.UUID

interface InvitationJpaRepository : CrudRepository<InvitationJpaEntity, UUID> {
    fun findByInvitationCode(invitationCode: String): InvitationJpaEntity?
}
