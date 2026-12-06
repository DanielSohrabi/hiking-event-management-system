package seg3102.carhms.application.usecases

import seg3102.carhms.application.dtos.queries.SignUpHikeDto
import seg3102.carhms.application.dtos.queries.SignUpHikeResultDto

interface SignUpForHike {
    fun signUpForHike(signUpInfo: SignUpHikeDto): SignUpHikeResultDto
}
