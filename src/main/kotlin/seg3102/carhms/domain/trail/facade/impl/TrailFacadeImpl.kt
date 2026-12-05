package seg3102.carhms.domain.trail.facade.impl

import seg3102.carhms.domain.trail.entities.Trail
import seg3102.carhms.domain.trail.facade.TrailFacade
import seg3102.carhms.domain.trail.repositories.TrailRepository
import java.util.UUID

class TrailFacadeImpl(
    private val trailRepository: TrailRepository
) : TrailFacade {

    override fun getAllTrails(): List<Trail> = trailRepository.findAll()

    override fun getTrail(trailId: UUID): Trail? = trailRepository.find(trailId)
}
