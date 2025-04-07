package vn.vietlife

import org.jxls.common.PublicContext
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAccessor

class DateUtils : ANeedsPublicContext() {
    private var context: PublicContext? = null

    override val functionName = "DateUtils"

    companion object {
        private const val PATTERN_DATE: String = "dd/MM/yyyy"
        private const val PATTERN_TIME: String = "HH:mm"
        private const val PATTERN_DATE_TIME: String = "dd/MM/yyyy HH:mm"
        val FORMATTER_DATE: DateTimeFormatter = DateTimeFormatter.ofPattern(PATTERN_DATE)
        val FORMATTER_TIME: DateTimeFormatter = DateTimeFormatter.ofPattern(PATTERN_TIME)
        val FORMATTER_DATE_TIME: DateTimeFormatter = DateTimeFormatter.ofPattern(PATTERN_DATE_TIME)
    }

    fun formatDate(date: TemporalAccessor?): String {
        return if (date == null) "" else FORMATTER_DATE.format(date)
    }

    fun formatTime(date: TemporalAccessor?): String {
        return if (date == null) "" else FORMATTER_TIME.format(date)
    }

    fun formatDateTime(date: TemporalAccessor?): String {
        return if (date == null) "" else FORMATTER_DATE_TIME.format(date)
    }

    fun getVietnameseDayName(date: Any): String {
        try {
            val localDate: LocalDate = when (date) {
                is LocalDateTime -> date.toLocalDate()
                else -> date as LocalDate
            }
            return when (localDate.dayOfWeek.value) {
                1 -> "Thứ Hai"
                2 -> "Thứ Ba"
                3 -> "Thứ Tư"
                4 -> "Thứ Năm"
                5 -> "Thứ Sáu"
                6 -> "Thứ Bảy"
                7 -> "Chủ Nhật"
                else -> "Unknown"
            }
        } catch (e: Exception) {
            return ""
        }
    }

    override fun setPublicContext(context: PublicContext?) {
        this.context = context
    }

}