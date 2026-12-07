package seg3102.carhms.infrastructure.web.api

/**
 * Canadian postal codes ("K1A 0B1"): letter-digit-letter, optional single space, digit-letter-digit.
 * D, F, I, O, Q and U are never used, and W and Z are never the first letter.
 */
object PostalCode {
    private val PATTERN = Regex(
        "^[ABCEGHJKLMNPRSTVXY]\\d[ABCEGHJKLMNPRSTVWXYZ] ?\\d[ABCEGHJKLMNPRSTVWXYZ]\\d$",
        RegexOption.IGNORE_CASE,
    )

    const val MESSAGE = "Postal code must be a valid Canadian postal code, such as K1A 0B1"

    fun isValid(value: String): Boolean = PATTERN.matches(value.trim())

    /** "k1a0b1" or "k1a 0b1" -> "K1A 0B1". Call only after isValid. */
    fun format(value: String): String {
        val compact = value.trim().replace(" ", "").uppercase()
        return "${compact.substring(0, 3)} ${compact.substring(3)}"
    }
}
