package seg3102.carhms.application.usecases

import seg3102.carhms.application.dtos.queries.HikeQueryDto
import seg3102.carhms.application.dtos.queries.HikeResultDto
import java.util.UUID

interface BrowseHikes {
    fun browseHikes(accountId: UUID? = null, hikeQuery: HikeQueryDto): List<HikeResultDto>
}