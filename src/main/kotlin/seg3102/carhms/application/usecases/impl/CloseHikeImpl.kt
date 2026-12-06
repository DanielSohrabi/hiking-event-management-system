package seg3102.carhms.application.usecases.impl

import seg3102.carhms.application.usecases.CloseHike
import seg3102.carhms.domain.hikemanagement.facade.HikeFacade
import java.util.UUID

class CloseHikeImpl(
    private val hikeFacade: HikeFacade
) : CloseHike {

    override fun closeHike(hikeId: UUID, actorId: UUID?): Boolean {
        return hikeFacade.closeHike(hikeId, actorId)
    }
}