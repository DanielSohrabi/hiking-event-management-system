package seg3102.carhms.infrastructure.jpa.entities

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.util.UUID

@Entity
@Table(name = "invitations")
class InvitationJpaEntity(
    @Id var id: UUID,
    @Column(name = "invitation_code", nullable = false, unique = true) var invitationCode: String,
    @Column(name = "is_active", nullable = false) var isActive: Boolean = true
)
