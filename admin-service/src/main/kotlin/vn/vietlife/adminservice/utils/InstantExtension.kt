package vn.vietlife.adminservice.utils

import java.time.*

fun Instant.toLocalDateTime(offset: ZoneOffset): LocalDateTime {
    return this.atOffset(offset).toLocalDateTime()
}

fun Instant.toLocalDateTime(zoneId: ZoneId): LocalDateTime {
    return this.atZone(zoneId).toLocalDateTime()
}

fun Instant.toLocalDate(offset: ZoneOffset): LocalDate {
    return this.toLocalDateTime(offset).toLocalDate()
}

fun Instant.toLocalDate(zoneId: ZoneId): LocalDate {
    return this.toLocalDateTime(zoneId).toLocalDate()
}

fun Instant.toLocalTime(offset: ZoneOffset): LocalTime {
    return this.toLocalDateTime(offset).toLocalTime()
}

fun Instant.toLocalTime(zoneId: ZoneId): LocalTime {
    return this.toLocalDateTime(zoneId).toLocalTime()
}


