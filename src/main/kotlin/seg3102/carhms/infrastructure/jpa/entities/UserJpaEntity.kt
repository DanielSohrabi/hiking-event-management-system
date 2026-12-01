package seg3102.carhms.infrastructure.jpa.entities

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import seg3102.carhms.domain.userauthentication.Role
import java.util.UUID

/** passwordHash is BCrypt hash. */
@Entity
@Table(name = "users")
class UserJpaEntity(
    @Id var id: UUID,
    @Column(nullable = false, unique = true) var email: String,
    @Column(name = "password_hash", nullable = false) var passwordHash: String,
    @Enumerated(EnumType.STRING) @Column(nullable = false) var role: Role,
    @Column(nullable = false) var enabled: Boolean = true
)
