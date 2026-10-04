package application.usecases

import java.util.UUID

interface SendHikeReminder {
    fun sendHikeReminder(hikeId: UUID)
}