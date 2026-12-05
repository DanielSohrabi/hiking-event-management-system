package seg3102.carhms.infrastructure.web.api

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import seg3102.carhms.application.usecases.CancelSignUp
import java.util.UUID

@RestController
@RequestMapping("/api/hikes")
class HikesApiController(
    private val cancelSignUp: CancelSignUp,
    private val currentUser: CurrentUser,
) {

    @DeleteMapping("/{hikeId}/signups/{signUpId}")
    fun cancelSignUp(
        @PathVariable hikeId: UUID,
        @PathVariable signUpId: UUID,
    ): ResponseEntity<Unit> {
        currentUser.id()
        if (!cancelSignUp.cancelSignUp(hikeId, signUpId)) {
            throw ApiException(
                HttpStatus.CONFLICT,
                "CANCEL_SIGNUP_REJECTED",
                "The sign-up could not be cancelled",
            )
        }
        return ResponseEntity.noContent().build()
    }
}
