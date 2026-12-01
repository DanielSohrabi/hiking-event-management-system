package seg3102.carhms.contracts.testStubs.repositories

import seg3102.carhms.domain.trail.entities.Trail
import seg3102.carhms.domain.trail.repositories.TrailRepository
import java.util.UUID

class TrailRepositoryStub : TrailRepository {
    private val trails = mutableMapOf<UUID, Trail>()

    override fun find(trailId: UUID): Trail? = trails[trailId]

    override fun findAll(): List<Trail> = trails.values.toList()

    override fun save(trail: Trail) {
        trails[trail.id] = trail
    }
}
