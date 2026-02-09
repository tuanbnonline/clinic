package vn.vietlife.utils

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.*

object DateFormatUtil {

    private const val PATTERN_DATE = "dd/MM/yyyy"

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

}
