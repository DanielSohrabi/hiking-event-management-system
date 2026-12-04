package seg3102.carhms.domain.hikemanagement.repositories

import seg3102.carhms.application.dtos.queries.HikeQueryDto
import seg3102.carhms.application.dtos.queries.SkillLevel
import seg3102.carhms.domain.hikemanagement.entities.Hike
import java.util.UUID

interface HikeRepository {
    fun find(hikeId: UUID): Hike?
    fun findAll(): List<Hike>
    fun findByQuery(hikeQuery: HikeQueryDto, skillLevel: SkillLevel?): List<Hike>?
    fun findByDateAsc(skillLevel: SkillLevel?): List<Hike>?
    fun save(hike: Hike)
}

