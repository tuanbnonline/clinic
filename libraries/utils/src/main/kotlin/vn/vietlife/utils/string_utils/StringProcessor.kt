package vn.vietlife.utils.string_utils

import vn.vietlife.utils.exception.AppException
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class TemplateException(code: String, message: String) : AppException(code, message)

class TemplateProcessor(
    private val resolvers: Map<String, Any?>, // Map of variable names to their values
) {
    private val defaultDateFormat = "dd/MM/yyyy"

    fun process(template: String): String {
        val regex = """\$\{\s*(\w+)\s*(?:,\s*([^}\s]+)\s*)?}""".toRegex()
        // Matches ${variable,format} or ${variable}
        return regex.replace(template) { match ->
            val key = match.groupValues[1].trim() // Variable name
            val format = match.groupValues.getOrNull(2)?.trim() // Optional format
            val value = resolvers[key] ?: throw TemplateException("valueIsNull", "Value is null with key: $key")

            formatValue(value, format)
        }
    }

    private fun formatValue(value: Any?, format: String?): String {
        return when (value) {
            is LocalDate -> {
                var effectiveFormat = format?.trim()
                if (effectiveFormat.isNullOrBlank()) effectiveFormat = defaultDateFormat
                try {
                    value.format(DateTimeFormatter.ofPattern(effectiveFormat))
                } catch (e: IllegalArgumentException) {
                    throw TemplateException("invalidDateFormat", "Invalid date format: $format")
                }
            }

            is Number -> {
                val effectiveFormat = format?.trim()
                if (effectiveFormat.isNullOrBlank()) {
                    value.toString()
                } else {
                    effectiveFormat.toIntOrNull()?.let { "%0${it}d".format(value) }
                        ?: throw TemplateException("invalidIntegerFormat", "Invalid integer format: $effectiveFormat")
                }
            }

            else -> value.toString() // Default for unformatted types
        }
    }

}


