package vn.vietlife.utils

import java.sql.Timestamp
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.*
import org.slf4j.LoggerFactory

object DateFormatUtil {

    private val log = LoggerFactory.getLogger(DateFormatUtil::class.java)

    private const val PATTERN_DATE = "dd/MM/yyyy"
    private const val PATTERN_DATE_TIME_INPUT = "dd/MM/yyyy HH:mm:ss"
    private const val PATTERN_DATE_TIME_OUTPUT = "dd/MM/yyyy HH:mm"

    /**
     * Format LocalDate
     */
    fun format(date: LocalDate?, pattern: String = PATTERN_DATE): String? {
        if (date == null) return null
        return date.format(DateTimeFormatter.ofPattern(pattern))
    }

    /**
     * Format LocalDateTime
     */
    fun format(dateTime: LocalDateTime?, pattern: String = PATTERN_DATE): String? {
        if (dateTime == null) return null
        return dateTime.format(DateTimeFormatter.ofPattern(pattern))
    }

    /**
     * Format java.util.Date (legacy)
     */
    fun format(date: Date?, pattern: String = PATTERN_DATE): String? {
        if (date == null) return null
        return DateTimeFormatter.ofPattern(pattern)
            .withZone(ZoneId.systemDefault())
            .format(date.toInstant())
    }

    /**
     * Format from day / month / year
     */
    fun format(day: Int?, month: Int?, year: Int?): String? {
        if (day == null || month == null || year == null) return null
        return "%02d/%02d/%04d".format(day, month, year)
    }

    fun formatDateTimeString(
        dateTimeStr: String?,
        inputPattern: String = PATTERN_DATE_TIME_INPUT,
        outputPattern: String = PATTERN_DATE_TIME_OUTPUT
    ): String? {

        if (dateTimeStr.isNullOrBlank()) return null

        return try {
            val inputFormatter = DateTimeFormatter.ofPattern(inputPattern)
            val outputFormatter = DateTimeFormatter.ofPattern(outputPattern)

            val dateTime = LocalDateTime.parse(dateTimeStr, inputFormatter)
            dateTime.format(outputFormatter)
        } catch (e: Exception) {
            null
        }
    }

    fun formatDateTimeString(
        timestamp: Timestamp?,
        outputPattern: String = PATTERN_DATE_TIME_OUTPUT
    ): String? {
        return try {
            timestamp
                ?.toLocalDateTime()
                ?.format(DateTimeFormatter.ofPattern(outputPattern))
        } catch (e: Exception) {
            log.error("Error formatting timestamp: {}", timestamp, e)
            null
        }
    }

    fun formatLocalDate(
        date: LocalDate?,
        outputPattern: String = PATTERN_DATE
    ): String? {
        return try {
            date?.format(DateTimeFormatter.ofPattern(outputPattern))
        } catch (e: Exception) {
            log.error("Error formatting localDate: {}", date, e)
            null
        }
    }

}
