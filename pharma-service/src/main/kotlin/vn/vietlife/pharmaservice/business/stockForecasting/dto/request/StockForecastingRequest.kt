package vn.vietlife.pharmaservice.business.stockForecasting.dto.request

import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.Min
import org.jetbrains.annotations.NotNull
import vn.vietlife.core.constant.ForecastType
import vn.vietlife.core.constant.pharma.StockForecastStatus
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.*

data class StockForecastingRequest(
    var code: String? = null,
    @field:NotNull
    var stockPeriodId: UUID? = null,
    var dateTime: LocalDateTime? = LocalDateTime.now(),
//    var time: LocalTime? = null,
    var purposeId: UUID? = null,
    var storageOrder: UUID? = null,
    var storageRequested: UUID? = null,
    @field:NotNull
    var employeeOrder: UUID? = null,
    var pharmaType: UUID? = null,
    var status: StockForecastStatus? = StockForecastStatus.DRAFT,
    var suggestionDate: LocalDate? = null,
    var approveId: UUID? = null,
    var approveName: String? = null,
    var approveDateTime: LocalDateTime? = null,
//    var approveTime: LocalTime? = null,
    var note: String? = null,
    var type: ForecastType? = null,

    var supplierId: UUID? = null,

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
    var id: UUID? = null,
    var stockForecastingId: UUID? = null,
    @field:NotNull
    var pharmaId: UUID? = null,
    var unitId: UUID? = null,
    @field:Min(0)
    var planning: Double? = null,
    @field:Min(0)
    var quantity: Double? = null,
    @field:Min(0)
    var stockAmount: Double? = null,
    @field:Min(0)
    var stockBase: Double? = null,
    @field:Min(0)
    var usedQuantity: Double? = null,
    @field:Min(0)
    var quantityApproved: Double? = null,

    val latestSupplier: UUID? = null,
    @field:DecimalMin("0", message = "Giá tiền không được âm")
    val latestPrice: BigDecimal? = null,
    @field:DecimalMin("0", message = "Số tiền không được âm")
    val subjunctiveAmount: BigDecimal? = null,
)