package vn.vietlife.reportservice.utils

import java.time.LocalDate
import java.time.LocalDateTime

object DateRangeUtils {

    fun toDateTimeRange(
        start: LocalDate?,
        end: LocalDate?
    ): Pair<LocalDateTime?, LocalDateTime?> {

        val from = start?.atStartOfDay()
        val to = end?.plusDays(1)?.atStartOfDay()

        return from to to
    }
}