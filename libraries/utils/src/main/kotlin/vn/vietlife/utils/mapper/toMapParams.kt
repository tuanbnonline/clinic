package vn.vietlife.utils.mapper

import com.fasterxml.jackson.databind.JsonNode
import vn.vietlife.utils.string.StringFormat.Companion.snakeToCamel
import java.math.BigDecimal
import java.text.DecimalFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.reflect.full.memberProperties

inline fun <reified T : Any> T.toMapParams(
    uppercase: Boolean = true,
    truncateToMinute: Boolean = false
): Map<String, Any?> {
    val dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")
    val truncateToMinuteFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
    val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    return T::class.memberProperties.associate { prop ->
        val key = if (uppercase) prop.name
            .replace(Regex("([a-z])([A-Z])"), "$1_$2")
            .uppercase() else prop.name
        val value = when (val rawValue = prop.get(this)) {
            null -> ""
            is BigDecimal -> rawValue.toCurrency()
            is LocalDate -> rawValue.format(dateFormatter)
            is LocalDateTime -> if (truncateToMinute) rawValue.format(truncateToMinuteFormatter)
            else rawValue.format(dateTimeFormatter)

            else -> rawValue
        }
        key to value
    }
}

fun JsonNode.toMapParams(uppercase: Boolean = true): Map<String, Any?> {
    val result = mutableMapOf<String, Any?>()

    this.fields().forEach { (key, value) ->
        run {
            val k = if (uppercase) key
                .replace(Regex("([a-z])([A-Z])"), "$1_$2")
                .uppercase() else key

            result[k] = when {
                value.isValueNode -> value.asText()
                value.isObject -> value.toMapParams()
                value.isArray -> value.map {
                    if (it.isValueNode) it.asText() else it.toString()
                }

                else -> value.toString()
            }
        }
    }

    return result
}

fun BigDecimal.toCurrency(format: String = "#.###"): String {
    val format = DecimalFormat()
    return format.format(this)
}

fun Map<String, Any?>.withCamelCaseKeys(): Map<String, Any?> =
    this.entries.associate { (k, v) ->
        snakeToCamel(k) to v
    }