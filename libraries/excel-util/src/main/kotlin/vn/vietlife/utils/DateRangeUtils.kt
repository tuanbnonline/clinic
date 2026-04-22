package vn.vietlife.utils

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

object DateRangeUtils {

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

        val to = end?.plusDays(1)

        return start to to
    }

    fun Pair<LocalDateTime?, LocalDateTime?>.toDateRange() =
        this.first?.toLocalDate()?.atStartOfDay() to
                this.second?.toLocalDate()?.plusDays(1)?.atStartOfDay()

    fun Pair<LocalDate?, LocalDate?>.toDateRangeLocalDate() =
        this.first?.atStartOfDay() to
                this.second?.plusDays(1)?.atStartOfDay()

    fun toDateRangeString(
        start: String?,
        end: String?
    ): Pair<String?, String?> {

        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

        fun normalize(input: String?): LocalDate? {
            return input
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
                ?.substringBefore(" ")
                ?.let { LocalDate.parse(it) }
        }

        val from = normalize(start)
            ?.format(formatter)

        val to = normalize(end)
            ?.plusDays(1)
            ?.format(formatter)

        return from to to
    }

}