package vn.vietlife.pharmaservice.business.stockForecasting.dto.response

import vn.vietlife.core.constant.pharma.StockForecastStatus
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalTime
import java.util.*

data class StockForecastingDistributedPharmaResponse(
    var id: UUID? = null,
    var code: String? = null,
    var stockPeriodId: UUID? = null,
    var date: LocalDate? = null,
    var time: LocalTime? = null,
    var purposeId: UUID? = null,
    var storageOrder: UUID? = null,
    var employeeOrder: UUID? = null,
    var pharmaType: UUID? = null,
    var status: StockForecastStatus? = null,
    var suggestionDate: LocalDate? = null,
    var approveId: UUID? = null,
    var approveName: String? = null,
    var approveDate: LocalDate? = null,
    var approveTime: LocalTime? = null,
    var note: String? = null,
    var isActive: Boolean? = null,
    var isDeleted: Boolean? = null,

    var details: MutableList<StockForecastingDistributedPharmaDetail> = mutableListOf(),
)

data class StockForecastingDistributedPharmaDetail(
    var storageId: UUID? = null,
    var pharmaId: UUID? = null,
    var pharmaName: String? = null,
    var unitId: UUID? = null,
    var unitName: String? = null,
    var batchNumber: String? = null,
    var pricePurchase: BigDecimal? = null,
    var priceCost: BigDecimal? = null,
    //Số lượng điều chuyển
    //Sau khi phân lô sẽ chính là số lượng điều chuyển
    var quantity: Double? = null,
    //Số lượng dự trù
    var forecastQuantity: Double? = null,
    var expireDate: LocalDate? = null,
    //Tồn kho
    var stockAmount: Double? = null,
    var quantityApproved: Double? = null,
    //Định mức
    var stockBase: Double? = null,
    var docReceiptId: UUID? = null,
)
