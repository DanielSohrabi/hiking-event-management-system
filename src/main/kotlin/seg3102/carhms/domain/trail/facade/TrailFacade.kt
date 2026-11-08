package seg3102.carhms.domain.trail.facade

import seg3102.carhms.domain.trail.entities.Trail
import java.util.UUID

interface TrailFacade {
    fun getTrail(trailId: UUID): Trail?
}
