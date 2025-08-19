package vn.vietlife.`word-utils`

import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAccessor

class DateUtils {
    companion object {
        private const val PATTERN_DATE: String = "dd/MM/yyyy"
        private const val PATTERN_TIME: String = "HH:mm"
        private val FORMATTER_DATE: DateTimeFormatter = DateTimeFormatter.ofPattern(PATTERN_DATE)
        private val FORMATTER_TIME: DateTimeFormatter = DateTimeFormatter.ofPattern(PATTERN_TIME)

        fun formatDate(date: TemporalAccessor?): String {
            return if (date == null) "" else FORMATTER_DATE.format(date)
        }

        fun formatTime(date: TemporalAccessor?): String {
            return if (date == null) "" else FORMATTER_TIME.format(date)
        }
    }


}

fun TemporalAccessor?.formatDate(): String {
    return if (this != null) DateUtils.formatDate(this) else ""
}