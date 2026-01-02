package vn.vietlife.customerservice.ultil

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

object DateFormat {

    private val DATE_FORMATTER: DateTimeFormatter =
        DateTimeFormatter.ofPattern("dd/MM/yyyy")

    private val DATETIME_FORMATTER: DateTimeFormatter =
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")

    /**
     * Format LocalDate to String (dd/MM/yyyy)
     */
    fun formatDate(date: LocalDate?): String {
        if (date == null) return ""
        return try {
            date.format(DATE_FORMATTER)
        } catch (ex: Exception) {
            ""
        }
    }

    /**
     * Format LocalDateTime to String (dd/MM/yyyy)
     */
    fun formatDate(dateTime: LocalDateTime?): String {
        if (dateTime == null) return ""
        return try {
            dateTime.toLocalDate().format(DATE_FORMATTER)
        } catch (ex: Exception) {
            ""
        }
    }

    /**
     * Format LocalDateTime to String (dd/MM/yyyy HH:mm)
     */
    fun formatDateTime(dateTime: LocalDateTime?): String {
        if (dateTime == null) return ""
        return try {
            dateTime.format(DATETIME_FORMATTER)
        } catch (ex: Exception) {
            ""
        }
    }
}