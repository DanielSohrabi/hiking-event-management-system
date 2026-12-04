package seg3102.carhms.contracts.testStubs.repositories

import seg3102.carhms.application.dtos.queries.HikeQueryDto
import seg3102.carhms.application.dtos.queries.SkillLevel
import seg3102.carhms.domain.hikemanagement.entities.Hike
import seg3102.carhms.domain.hikemanagement.repositories.HikeRepository
import java.util.UUID

class HikeRepositoryStub : HikeRepository {
    private val hikes = mutableMapOf<UUID, Hike>()

    override fun find(hikeId: UUID): Hike? = hikes[hikeId]

    override fun findAll(): List<Hike> = hikes.values.sortedBy { it.schedule.startDate }

    override fun findByQuery(
        hikeQuery: HikeQueryDto,
        skillLevel: SkillLevel?
    ): List<Hike>? {
        return hikes.values.filter { hike ->
            (hikeQuery.date == null || hike.schedule.startDate.toLocalDate() == hikeQuery.date) &&
                (hikeQuery.difficulty == null ||
                    hike.difficulty.equals(hikeQuery.difficulty.toString(), ignoreCase = true))
        }
    }

    override fun findByDateAsc(skillLevel: SkillLevel?): List<Hike>? {
        return hikes.values.sortedBy { it.schedule.startDate }
    }

    override fun save(hike: Hike) {
        hikes[hike.id] = hike
    }
}
