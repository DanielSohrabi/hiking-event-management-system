package seg3102.carhms.application.usecases

import java.util.UUID

interface CloseHike {
    fun closeHike(hikeId: UUID, actorId: UUID? = null): Boolean
}