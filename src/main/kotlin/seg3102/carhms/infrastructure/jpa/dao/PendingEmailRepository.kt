package seg3102.carhms.infrastructure.jpa.dao

import org.springframework.data.repository.CrudRepository
import seg3102.carhms.infrastructure.jpa.entities.PendingEmail
import java.util.UUID

interface PendingEmailRepository : CrudRepository<PendingEmail, UUID>
