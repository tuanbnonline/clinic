package vn.vietlife.utils.string

import java.security.SecureRandom


fun generateRandomString(length: Int): String {
    val allowedChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
    return (1..length)
        .map { allowedChars.random() }
        .joinToString("")
}

object SerialGenerator {

    private const val BASE36 = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    private const val TIME_LEN = 6
    private const val RAND_LEN = 3

    private val secureRandom = SecureRandom()

    fun generate(prefix: String? = null): String {
        val timePart = System.currentTimeMillis()
            .toString(36)
            .takeLast(TIME_LEN)
            .uppercase()

        val randomPart = buildString {
            repeat(RAND_LEN) {
                append(BASE36[secureRandom.nextInt(36)])
            }
        }

        val raw = timePart + randomPart
        val checksum = checksum36(raw)

        return if (prefix.isNullOrBlank()) {
            raw + checksum
        } else {
            "${prefix}_${raw}${checksum}"
        }
    }

    private fun checksum36(input: String): Char {
        val sum = input.sumOf { BASE36.indexOf(it) }
        return BASE36[sum % 36]
    }
}
