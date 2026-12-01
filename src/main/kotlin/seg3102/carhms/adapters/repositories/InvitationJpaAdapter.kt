package seg3102.carhms.adapters.repositories

import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import seg3102.carhms.adapters.repositories.converters.UserJpaConverter
import seg3102.carhms.domain.userauthentication.entities.Invitation
import seg3102.carhms.domain.userauthentication.repositories.InvitationRepository
import seg3102.carhms.infrastructure.jpa.dao.InvitationJpaRepository

@Component
class InvitationJpaAdapter(
    private val invitationRepository: InvitationJpaRepository,
    private val userJpaConverter: UserJpaConverter
) : InvitationRepository {

    @Transactional(readOnly = true)
    override fun findByCode(invitationCode: String): Invitation? =
        invitationRepository.findByInvitationCode(invitationCode.trim())?.let { userJpaConverter.toModel(it) }
}
