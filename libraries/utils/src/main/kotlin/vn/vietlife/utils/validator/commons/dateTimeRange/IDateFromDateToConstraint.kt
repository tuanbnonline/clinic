package vn.vietlife.utils.validator.commons.dateTimeRange

import java.time.LocalDateTime

interface IDateFromDateToConstraint {
    val isCreate: Boolean
    val dateFrom: LocalDateTime?
    val dateTo: LocalDateTime?
}