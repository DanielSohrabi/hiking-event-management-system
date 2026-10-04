package application.usecases

import java.util.UUID

interface CloseHike {
    fun closeHike(hikeId: UUID)
}