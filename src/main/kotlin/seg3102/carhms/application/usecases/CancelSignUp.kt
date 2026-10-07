package seg3102.carhms.application.usecases

import java.util.UUID


interface CancelSignUp {
    fun cancelSignUp(hikerId: UUID, signUpId: UUID): Boolean
}