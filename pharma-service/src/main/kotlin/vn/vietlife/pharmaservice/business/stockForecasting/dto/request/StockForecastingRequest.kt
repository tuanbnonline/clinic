package vn.vietlife.pharmaservice.business.stockForecasting.dto.request

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

data class StockForecastingRequest(
    var code: String? = null,
    var stockPeriodId: Long? = null,
    var dateTime: LocalDateTime? = null,
//    var time: LocalTime? = null,
    var purposeId: Long? = null,
    var storageOrder: Long? = null,
    var employeeOrder: Long? = null,
    var pharmaType: Long? = null,
    var status: String? = null,
    var approveId: Long? = null,
    var approveName: String? = null,
    var approveDateTime: LocalDateTime? = null,
//    var approveTime: LocalTime? = null,
    var note: String? = null,

    var stockForecastingDetails: List<StockForecastingDetailRequest> = emptyList(),
) {
    val date: LocalDate?
        get() = dateTime?.toLocalDate()
    val time: LocalTime?
        get() = dateTime?.toLocalTime()
    val approveDate: LocalDate?
        get() = approveDateTime?.toLocalDate()
    val approveTime: LocalTime?
        get() = approveDateTime?.toLocalTime()
}

data class StockForecastingDetailRequest(
    var stockForecastingId: Long? = null,
    var pharmaId: Long? = null,
    var unitId: Long? = null,
    var planning: Int? = null,
    var quantity: Int? = null,
    var stockAmount: Int? = null,
    var stockBase: Int? = null,
    var usedQuantity: Int? = null,
    var quantityApproved: Int? = null,
) {
}