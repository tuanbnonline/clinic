package vn.vietlife.adminservice.constant

// P1: chuyển từ schedule-service (đã giải thể) vào admin-service
object CronExpressions {
    // Seconds
    const val EVERY_SECOND = "* * * * * *"
    const val EVERY_5_SECONDS = "*/5 * * * * *"
    const val EVERY_10_SECONDS = "*/10 * * * * *"

    // Minutes
    const val EVERY_MINUTE = "0 * * * * *"
    const val EVERY_5_MINUTES = "0 */5 * * * *"

    // Hours
    const val EVERY_HOUR = "0 0 * * * *"
    const val EVERY_HOUR_AT_30 = "0 30 * * * *"

    // Daily
    const val EVERY_DAY_AT_MIDNIGHT = "0 0 0 * * *"
    const val EVERY_DAY_AT_730 = "0 30 7 * * *"

    // Monthly
    const val FIRST_DAY_OF_MONTH = "0 0 0 1 * *"
    const val LAST_DAY_OF_MONTH = "0 59 23 L * *"

    // Weekly
    const val MONDAY_AT_8 = "0 0 8 * * MON"
    const val WEEKDAYS_AT_9 = "0 0 9 * * MON-FRI"
}
