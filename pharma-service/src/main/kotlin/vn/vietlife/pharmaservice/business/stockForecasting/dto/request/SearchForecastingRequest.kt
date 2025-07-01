package vn.vietlife.pharmaservice.business.stockForecasting.dto.request

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime


data class SearchForecastingRequest(
    var storageId: Long? = null,
    var pharmaType: Long? = null,
    var fromDateTime: LocalDateTime? = null,
    var toDateTime: LocalDateTime? = null,
    var fromApproveDateTime: LocalDateTime? = null,
    var toApproveDateTime: LocalDateTime? = null,
    var isActive: Boolean? = null,
    var code: String? = null,
) {
    val fromDate: LocalDate?
        get() = fromDateTime?.toLocalDate()
    val toDate: LocalDate?
        get() = toDateTime?.toLocalDate()
    val fromTime: LocalTime?
        get() = fromDateTime?.toLocalTime()
    val toTime: LocalTime?
        get() = toDateTime?.toLocalTime()

    val fromApproveDate: LocalDate?
        get() = fromApproveDateTime?.toLocalDate()
    val toApproveDate: LocalDate?
        get() = toApproveDateTime?.toLocalDate()
    val fromApproveTime: LocalTime?
        get() = fromApproveDateTime?.toLocalTime()
    val toApproveTime: LocalTime?
        get() = toApproveDateTime?.toLocalTime()
}
