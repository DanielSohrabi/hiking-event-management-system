package seg3102.carhms.application.usecases

import seg3102.carhms.application.dtos.queries.SignUpHikeDto

interface SignUpForHike {
    fun signUpForHike(signUpInfo: SignUpHikeDto): String
}
