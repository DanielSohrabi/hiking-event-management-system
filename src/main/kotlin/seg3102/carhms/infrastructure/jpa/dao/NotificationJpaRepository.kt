package seg3102.carhms.infrastructure.jpa.dao

import org.springframework.data.repository.CrudRepository
import seg3102.carhms.infrastructure.jpa.entities.NotificationJpaEntity
import java.util.UUID

interface NotificationJpaRepository : CrudRepository<NotificationJpaEntity, UUID>
