package vn.vietlife.pharmaservice.business.stockForecasting.dto.request

import org.jetbrains.annotations.NotNull
import vn.vietlife.pharmaservice.business.constant.StockForecastStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

data class StockForecastingRequest(
    var code: String? = null,
    @field:NotNull
    var stockPeriodId: Long? = null,
    var dateTime: LocalDateTime? = LocalDateTime.now(),
//    var time: LocalTime? = null,
    var purposeId: Long? = null,
    var storageOrder: Long? = null,
    @field:NotNull
    var employeeOrder: Long? = null,
    var pharmaType: Long? = null,
    var status: StockForecastStatus? = StockForecastStatus.DRAFT,
    var suggestionDate: LocalDate? = null,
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
    var id: Long? = null,
    var stockForecastingId: Long? = null,
    @field:NotNull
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