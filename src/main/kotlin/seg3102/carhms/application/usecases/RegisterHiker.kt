package seg3102.carhms.application.usecases

import seg3102.carhms.application.dtos.queries.HikerCreateDto
import java.util.UUID

interface RegisterHiker {
    fun registerHiker(hikerInfo: HikerCreateDto): UUID?
}