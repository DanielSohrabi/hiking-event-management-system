package seg3102.carhms.adapters.repositories

import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import seg3102.carhms.adapters.repositories.converters.HikeJpaConverter
import seg3102.carhms.application.dtos.queries.HikeQueryDto
import seg3102.carhms.application.dtos.queries.SkillLevel
import seg3102.carhms.domain.hikemanagement.entities.Hike
import seg3102.carhms.domain.hikemanagement.entities.HikeStatus
import seg3102.carhms.domain.hikemanagement.repositories.HikeRepository
import seg3102.carhms.domain.trail.entities.DifficultyLevel
import seg3102.carhms.infrastructure.jpa.dao.HikeJpaRepository
import seg3102.carhms.infrastructure.jpa.dao.TrailJpaRepository
import java.time.Clock
import java.time.LocalDateTime
import java.util.UUID

@Component
class HikeJpaAdapter(
    private val hikeRepository: HikeJpaRepository,
    private val trailRepository: TrailJpaRepository,
    private val hikeJpaConverter: HikeJpaConverter,
    private val clock: Clock
) : HikeRepository {

    @Transactional(readOnly = true)
    override fun find(hikeId: UUID): Hike? =
        hikeRepository.findById(hikeId).map { hikeJpaConverter.toModel(it) }.orElse(null)

    @Transactional(readOnly = true)
    override fun findAll(): List<Hike> =
        hikeRepository.findAllByOrderByStartDateAsc().map { hikeJpaConverter.toModel(it) }

    /**
     * Browsing: only hikes that can still be joined (OPEN or FULL, i.e. waitlist), soonest first.
     * Filters: trail name (contains, ignoring case), start day, difficulty (ordinal of DifficultyLevel),
     * and, for a signed-in hiker, hikes at most one level above their skill level.
     */
    @Transactional(readOnly = true)
    override fun findByQuery(hikeQuery: HikeQueryDto, skillLevel: SkillLevel?): List<Hike> {
        val trailIds: Set<UUID>? = hikeQuery.trailName?.takeIf { it.isNotBlank() }?.let { name ->
            trailRepository.findAll().filter { it.name.contains(name.trim(), ignoreCase = true) }.map { it.id }.toSet()
        }
        return browsable(skillLevel).filter { hike ->
            (trailIds == null || hike.trailId in trailIds) &&
                (hikeQuery.date == null || hike.schedule.startDate.toLocalDate() == hikeQuery.date) &&
                (hikeQuery.difficulty == null || difficultyOrdinal(hike) == hikeQuery.difficulty)
        }
    }

    @Transactional(readOnly = true)
    override fun findByDateAsc(skillLevel: SkillLevel?): List<Hike> = browsable(skillLevel)

    @Transactional
    override fun save(hike: Hike) {
        hikeRepository.save(hikeJpaConverter.toJpa(hike))
    }

    private fun browsable(skillLevel: SkillLevel?): List<Hike> {
        val now = LocalDateTime.now(clock)
        return hikeRepository.findAllByOrderByStartDateAsc()
            .map { hikeJpaConverter.toModel(it) }
            .filter { it.status == HikeStatus.OPEN || it.status == HikeStatus.FULL }
            .filter { it.schedule.registrationDeadline.isAfter(now) }
            .filter { skillLevel == null || (difficultyOrdinal(it) ?: 0) <= skillLevel.ordinal + 1 }
    }

    private fun difficultyOrdinal(hike: Hike): Int? =
        runCatching { DifficultyLevel.valueOf(hike.difficulty.trim().uppercase()).ordinal }.getOrNull()
}
