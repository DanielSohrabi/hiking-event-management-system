package seg3102.carhms.domain.hikemanagement.repositories

import seg3102.carhms.domain.hikemanagement.entities.Hike
import java.util.UUID

interface HikeRepository {
    fun find(hikeId: UUID): Hike?
    fun save(hike: Hike)
}

