package seg3102.carhms.contracts.testStubs.repositories

import seg3102.carhms.domain.hikemanagement.entities.Hike
import seg3102.carhms.domain.hikemanagement.repositories.HikeRepository
import java.util.UUID

class HikeRepositoryStub : HikeRepository {
    private val hikes = mutableMapOf<UUID, Hike>()

    override fun find(hikeId: UUID): Hike? = hikes[hikeId]

    override fun save(hike: Hike) {
        hikes[hike.id] = hike
    }
}
