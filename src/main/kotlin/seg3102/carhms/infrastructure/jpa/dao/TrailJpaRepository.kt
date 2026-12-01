package seg3102.carhms.infrastructure.jpa.dao

import org.springframework.data.repository.CrudRepository
import seg3102.carhms.infrastructure.jpa.entities.TrailJpaEntity
import java.util.UUID

interface TrailJpaRepository : CrudRepository<TrailJpaEntity, UUID> {
    fun findByName(name: String): TrailJpaEntity?
}
