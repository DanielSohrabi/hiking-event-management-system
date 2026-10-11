package seg3102.carhms.application.usecases

import seg3102.carhms.application.dtos.queries.HikeQueryDto
import java.util.UUID

interface BrowseHikes {
    fun browseHikes(hikerId: UUID? = null, hikeQuery: HikeQueryDto)
}