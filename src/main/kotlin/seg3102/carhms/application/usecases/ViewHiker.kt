package seg3102.carhms.application.usecases

import seg3102.carhms.application.dtos.responses.HikerViewDto
import java.util.UUID

interface ViewHiker {
    fun getHiker(hikerId: UUID): HikerViewDto?
    fun getHikerByUserAccountId(userAccountId: UUID): HikerViewDto?
    fun getAllHikers(): List<HikerViewDto>
}
