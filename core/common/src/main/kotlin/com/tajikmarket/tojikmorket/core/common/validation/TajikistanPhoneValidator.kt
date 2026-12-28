package com.tajikmarket.tojikmorket.core.common.validation

object TajikistanPhoneValidator {
    private const val COUNTRY_CODE = "992"
    private const val LOCAL_DIGIT_COUNT = 9
    private const val FULL_DIGIT_COUNT = 12
    private val SEPARATORS = setOf(' ', '-', '(', ')')

    fun isValid(input: String): Boolean = normalizeDigitsOnly(input) != null

    fun normalizeDigitsOnly(input: String): String? {
        val cleaned = cleanInput(input)
        val digitsOnly =
            if (cleaned.startsWith("+")) {
                cleaned.removePrefix("+")
            } else {
                cleaned
            }
        if (digitsOnly.isEmpty() || !digitsOnly.all { it in '0'..'9' }) {
            return null
        }
        return when {
            digitsOnly.length == LOCAL_DIGIT_COUNT -> "$COUNTRY_CODE$digitsOnly"
            digitsOnly.length == FULL_DIGIT_COUNT && digitsOnly.startsWith(COUNTRY_CODE) -> digitsOnly
            else -> null
        }
    }

    fun normalizeE164(input: String): String? = normalizeDigitsOnly(input)?.let { "+$it" }

    private fun cleanInput(input: String): String =
        buildString {
            input.trim().forEach { ch ->
                val normalizedChar = normalizeDigit(ch)
                if (normalizedChar !in SEPARATORS) {
                    append(normalizedChar)
                }
            }
        }

    private fun normalizeDigit(ch: Char): Char =
        when (ch) {
            in '۰'..'۹' -> '0' + (ch - '۰')
            in '٠'..'٩' -> '0' + (ch - '٠')
            else -> ch
        }
}
