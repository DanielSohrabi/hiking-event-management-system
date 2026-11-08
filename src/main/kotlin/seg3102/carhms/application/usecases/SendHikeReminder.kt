package seg3102.carhms.application.usecases

import java.util.UUID

interface SendHikeReminder {
    fun sendHikeReminder(hikeId: UUID): Boolean
}