package vn.vietlife.utils.mapper

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.reflect.full.memberProperties

inline fun <reified T : Any> T.toMapParams(uppercase: Boolean = true): Map<String, Any?> {
    val dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")
    val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    return T::class.memberProperties.associate { prop ->
        val key = if (uppercase) prop.name
            .replace(Regex("([a-z])([A-Z])"), "$1_$2")
            .uppercase() else prop.name
        val value = when (val rawValue = prop.get(this)) {
            null -> ""
            is LocalDate -> rawValue.format(dateFormatter)
            is LocalDateTime -> rawValue.format(dateTimeFormatter)
            else -> rawValue
        }
        key to value
    }
}