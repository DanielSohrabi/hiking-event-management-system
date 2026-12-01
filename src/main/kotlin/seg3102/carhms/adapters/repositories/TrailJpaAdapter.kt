package seg3102.carhms.adapters.repositories

import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import seg3102.carhms.adapters.repositories.converters.TrailJpaConverter
import seg3102.carhms.domain.trail.entities.Trail
import seg3102.carhms.domain.trail.repositories.TrailRepository
import seg3102.carhms.infrastructure.jpa.dao.TrailJpaRepository
import java.util.UUID

@Component
class TrailJpaAdapter(
    private val trailRepository: TrailJpaRepository,
    private val trailJpaConverter: TrailJpaConverter
) : TrailRepository {

    @Transactional(readOnly = true)
    override fun find(trailId: UUID): Trail? =
        trailRepository.findById(trailId).map { trailJpaConverter.toModel(it) }.orElse(null)

    @Transactional(readOnly = true)
    override fun findAll(): List<Trail> =
        trailRepository.findAll().map { trailJpaConverter.toModel(it) }

    @Transactional
    override fun save(trail: Trail) {
        trailRepository.save(trailJpaConverter.toJpa(trail))
    }
}
