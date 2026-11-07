package seg3102.carhms.application.usecases

import java.util.UUID

interface CancelSignUp {
    fun cancelSignUp(hikeId: UUID, signUpId: UUID): Boolean
}
