package application.usecases

import seg3102.carhms.application.dtos.queries.HikeCreateDto
import java.util.UUID

interface CreateHike {
    fun createHike(organizerId: UUID, hikeInfo: HikeCreateDto): UUID
}

