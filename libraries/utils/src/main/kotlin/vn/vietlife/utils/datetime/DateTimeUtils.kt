package vn.vietlife.utils.datetime

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class DateTimeUtils {
    enum class FormatType(val format: String) {
        GEN_CODE("yyMMdd"),
    }


    companion object {
        fun formatDate(dateTime: LocalDate, formatType: FormatType = FormatType.GEN_CODE): String {
            val pattern = DateTimeFormatter.ofPattern(formatType.format)
            return dateTime.format(pattern)
        }

        fun formatDateTime(dateTime: LocalDateTime, formatType: FormatType = FormatType.GEN_CODE): String {
            val pattern = DateTimeFormatter.ofPattern(formatType.format)
            return dateTime.format(pattern)
        }

        fun toDateTimeRange(
            start: LocalDate?,
            end: LocalDate?
        ): Pair<LocalDateTime?, LocalDateTime?> {

            val from = start?.atStartOfDay()
            val to = end?.plusDays(1)?.atStartOfDay()

            return from to to
        }

        fun toDateTimeRange(
            start: LocalDateTime?,
            end: LocalDateTime?
        ): Pair<LocalDateTime?, LocalDateTime?> {

            val from = start
            val to = end?.plusSeconds(1)

            return from to to
        }
    }
}