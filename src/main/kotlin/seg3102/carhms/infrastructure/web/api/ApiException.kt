package seg3102.carhms.infrastructure.web.api

import org.springframework.http.HttpStatus

data class FieldError(
    val field: String,
    val message: String,
)

data class ApiError(
    val code: String,
    val message: String,
    val fieldErrors: List<FieldError>? = null,
)

class ApiException(
    val status: HttpStatus,
    val code: String,
    override val message: String,
    val fieldErrors: List<FieldError>? = null,
) : RuntimeException(message) {
    companion object {
        fun notFound(what: String) =
            ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "$what not found")

        fun validation(fieldErrors: List<FieldError>) =
            ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", "Invalid request data", fieldErrors)
    }
}
