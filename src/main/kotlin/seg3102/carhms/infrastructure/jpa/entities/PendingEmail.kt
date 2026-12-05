package seg3102.carhms.infrastructure.jpa.entities

import jakarta.persistence.*
import java.util.UUID

@Entity
@Table(name = "email_outbox")
class PendingEmail(
    @Id var id: UUID = UUID.randomUUID(),
    var recipient: String = "",
    @Column(columnDefinition = "text") var content: String = "",
)

