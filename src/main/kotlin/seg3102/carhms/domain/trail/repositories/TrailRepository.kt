package seg3102.carhms.domain.trail.repositories

import seg3102.carhms.domain.trail.entities.Trail
import java.util.UUID

interface TrailRepository {
    fun find(trailId: UUID): Trail?
    fun findAll(): List<Trail>
    fun save(trail: Trail)
}
