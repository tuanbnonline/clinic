package vn.vietlife.utils.query

import jakarta.persistence.Tuple
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.UUID
import java.util.Date

private val ZONE: ZoneId = ZoneId.of("Asia/Ho_Chi_Minh")

private fun Tuple.safeGet(name: String): Any? =
    try {
        this.get(name)
    } catch (e: Exception) {
        null
    }

fun Tuple.getString(name: String): String? =
    safeGet(name)?.toString()

fun Tuple.getUUID(name: String): UUID? =
    when (val v = safeGet(name)) {
        is UUID -> v
        is String -> runCatching { UUID.fromString(v) }.getOrNull()
        else -> null
    }

fun Tuple.getBoolean(name: String): Boolean =
    when (val v = safeGet(name)) {
        is Boolean -> v
        is Number -> v.toInt() != 0
        is String -> v.equals("true", true) || v == "1"
        else -> false
    }

fun Tuple.getInt(name: String): Int? =
    when (val v = safeGet(name)) {
        is Number -> v.toInt()
        is String -> v.toIntOrNull()
        else -> null
    }

fun Tuple.getLong(name: String): Long? =
    when (val v = safeGet(name)) {
        is Number -> v.toLong()
        is String -> v.toLongOrNull()
        else -> null
    }

fun Tuple.getDouble(name: String): Double? =
    when (val v = safeGet(name)) {
        is Number -> v.toDouble()
        is String -> v.toDoubleOrNull()
        else -> null
    }

fun Tuple.getLocalDate(name: String): LocalDate? =
    when (val v = safeGet(name)) {
        is LocalDate -> v
        is java.sql.Date -> v.toLocalDate()
        is java.sql.Timestamp -> v.toLocalDateTime().toLocalDate()
        is LocalDateTime -> v.toLocalDate()
        is Date -> Instant.ofEpochMilli(v.time).atZone(ZONE).toLocalDate()
        is String -> runCatching { LocalDate.parse(v) }.getOrNull()
        else -> null
    }

fun Tuple.getLocalDateTime(name: String): LocalDateTime? =
    when (val v = safeGet(name)) {
        is LocalDateTime -> v
        is java.sql.Timestamp -> v.toLocalDateTime()
        is java.sql.Date -> v.toLocalDate().atStartOfDay()
        is Date -> Instant.ofEpochMilli(v.time).atZone(ZONE).toLocalDateTime()
        is LocalDate -> v.atStartOfDay()
        is String -> runCatching { LocalDateTime.parse(v) }.getOrNull()
        else -> null
    }

fun Tuple.getDate(name: String): Date? =
    when (val v = safeGet(name)) {
        is Date -> v
        is java.sql.Date -> Date(v.time)
        is java.sql.Timestamp -> Date(v.time)
        is LocalDate -> Date.from(v.atStartOfDay(ZONE).toInstant())
        is LocalDateTime -> Date.from(v.atZone(ZONE).toInstant())
        is String -> runCatching {
            LocalDateTime.parse(v)
                .atZone(ZONE)
                .toInstant()
                .let { Date.from(it) }
        }.getOrNull()
        else -> null
    }