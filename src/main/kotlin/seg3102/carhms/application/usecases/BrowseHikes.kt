package application.usecases

import seg3102.carhms.application.dtos.queries.HikeQueryDto

interface BrowseHikes {
    fun browseHikes(hikeQuery: HikeQueryDto)
}