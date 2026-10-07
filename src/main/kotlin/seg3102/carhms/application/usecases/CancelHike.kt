package seg3102.carhms.application.usecases

import java.util.UUID

interface CancelHike {
    fun cancelHike(userId: UUID, hikeId: UUID, reason: String): Boolean
}
