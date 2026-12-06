package seg3102.carhms.application.services

import seg3102.carhms.application.dtos.queries.LatLngDto
import java.util.UUID

interface TrailMapService {
    fun routePoints(trailId: UUID): List<LatLngDto>
}
