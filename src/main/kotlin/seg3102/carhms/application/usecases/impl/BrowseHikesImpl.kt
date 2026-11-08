package seg3102.carhms.application.usecases.impl

import seg3102.carhms.application.usecases.BrowseHikes
import seg3102.carhms.domain.profilemanagement.facade.ProfileFacade
import seg3102.carhms.domain.hikemanagement.facade.HikeFacade

import seg3102.carhms.application.dtos.queries.HikeQueryDto
import seg3102.carhms.application.dtos.queries.SkillLevel
import seg3102.carhms.domain.hikemanagement.entities.Hike
import java.util.UUID

class BrowseHikesImpl(
    private val profileFacade: ProfileFacade,
    private val hikeFacade: HikeFacade,
): BrowseHikes {
    override fun browseHikes(hikerId: UUID?, hikeQuery: HikeQueryDto): List<Hike>? {
        var skillLevel: SkillLevel? = null
        
        if (hikerId != null) {
            skillLevel = profileFacade.getHikerSkillLevel(hikerId)
        }
        
        val hikes = hikeFacade.queryHike(hikeQuery, skillLevel)
        
        return hikes
    }
}