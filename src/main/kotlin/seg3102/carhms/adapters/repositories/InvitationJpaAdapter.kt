package seg3102.carhms.adapters.repositories

import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import seg3102.carhms.domain.userauthentication.entities.Invitation
import seg3102.carhms.domain.userauthentication.repositories.InvitationRepository
import seg3102.carhms.infrastructure.jpa.dao.InvitationJpaRepository
import seg3102.carhms.infrastructure.jpa.entities.InvitationJpaEntity

@Component
class InvitationJpaAdapter(
    private val invitationRepository: InvitationJpaRepository,
) : InvitationRepository {

    @Transactional(readOnly = true)
    override fun findByCode(invitationCode: String): Invitation? =
        invitationRepository.findByInvitationCode(invitationCode.trim())?.toModel()

    @Transactional
    override fun update(invitation: Invitation) {
        invitationRepository.save(invitation.toJpa())
    }

    private fun InvitationJpaEntity.toModel() = Invitation(id, invitationCode, isActive)

    private fun Invitation.toJpa() = InvitationJpaEntity(id, invitationCode, isActive)
}
