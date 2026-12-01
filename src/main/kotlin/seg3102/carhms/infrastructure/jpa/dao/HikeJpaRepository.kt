package seg3102.carhms.infrastructure.jpa.dao

import org.springframework.data.repository.CrudRepository
import seg3102.carhms.infrastructure.jpa.entities.HikeJpaEntity
import java.util.UUID

interface HikeJpaRepository : CrudRepository<HikeJpaEntity, UUID> {
    fun findAllByOrderByStartDateAsc(): List<HikeJpaEntity>
}
