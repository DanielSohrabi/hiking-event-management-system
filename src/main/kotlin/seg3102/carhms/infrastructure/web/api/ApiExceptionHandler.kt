package seg3102.carhms.infrastructure.web.api

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.core.AuthenticationException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import java.time.format.DateTimeParseException

@RestControllerAdvice(basePackages = ["seg3102.carhms.infrastructure.web.api"])
class ApiExceptionHandler {

    @ExceptionHandler(ApiException::class)
    fun handleApi(e: ApiException): ResponseEntity<ApiError> =
        error(e.status, e.code, e.message, e.fieldErrors)

    @ExceptionHandler(AuthenticationException::class)
    fun handleAuthentication(e: AuthenticationException): ResponseEntity<ApiError> =
        error(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Invalid email or password", null)

    @ExceptionHandler(AccessDeniedException::class)
    fun handleAccessDenied(e: AccessDeniedException): ResponseEntity<ApiError> =
        error(HttpStatus.FORBIDDEN, "FORBIDDEN", "Access denied", null)

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleInvalidBody(e: MethodArgumentNotValidException): ResponseEntity<ApiError> =
        validation(e.bindingResult.fieldErrors.map { FieldError(it.field, it.defaultMessage ?: "invalid") })

    @ExceptionHandler(MissingServletRequestParameterException::class)
    fun handleMissingParameter(e: MissingServletRequestParameterException): ResponseEntity<ApiError> =
        validation(listOf(FieldError(e.parameterName, "is required")))

    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun handleTypeMismatch(e: MethodArgumentTypeMismatchException): ResponseEntity<ApiError> =
        validation(listOf(FieldError(e.name, "has the wrong format")))

    @ExceptionHandler(DateTimeParseException::class)
    fun handleDateParse(e: DateTimeParseException): ResponseEntity<ApiError> =
        validation(listOf(FieldError("dateOfBirth", "Expected an ISO date like 1998-05-14")))

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgument(e: IllegalArgumentException): ResponseEntity<ApiError> =
        error(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", e.message ?: "Invalid request data", null)

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun handleUnreadable(e: HttpMessageNotReadableException): ResponseEntity<ApiError> =
        error(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", "Malformed request body or missing required field", null)

    private fun validation(fieldErrors: List<FieldError>): ResponseEntity<ApiError> =
        error(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", "Invalid request data", fieldErrors)

    private fun error(status: HttpStatus, code: String, message: String, fieldErrors: List<FieldError>?): ResponseEntity<ApiError> =
        ResponseEntity.status(status).body(ApiError(code, message, fieldErrors))
}
