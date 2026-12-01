package seg3102.carhms.infrastructure.jpa.dao

import org.springframework.data.repository.CrudRepository
import seg3102.carhms.infrastructure.jpa.entities.HikerJpaEntity
import java.util.UUID

interface HikerJpaRepository : CrudRepository<HikerJpaEntity, UUID> {
    fun findByUserAccountId(userAccountId: UUID): HikerJpaEntity?
}
