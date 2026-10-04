package application.usecases

import seg3102.carhms.application.dtos.queries.HikeInfoDto

interface BrowseHikes {
    fun browseHikes(hikeQuery: HikeQueryDto): HikeInfoDto
}