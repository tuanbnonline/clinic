package vn.vietlife.pharmaservice.business.stockForecasting.dto.response

import vn.vietlife.pharmaservice.business.constant.StockForecastStatus
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

data class StockForecastingDistributedPharmaResponse(
    var id: Long? = null,
    var code: String? = null,
    var stockPeriodId: Long? = null,
    var date: LocalDate? = null,
    var time: LocalTime? = null,
    var purposeId: Long? = null,
    var storageOrder: Long? = null,
    var employeeOrder: Long? = null,
    var pharmaType: Long? = null,
    var status: StockForecastStatus? = null,
    var suggestionDate: LocalDate? = null,
    var approveId: Long? = null,
    var approveName: String? = null,
    var approveDate: LocalDate? = null,
    var approveTime: LocalTime? = null,
    var note: String? = null,
    var isActive: Boolean? = null,
    var isDeleted: Boolean? = null,

    var details: MutableList<StockForecastingDistributedPharmaDetail> = mutableListOf(),
)

data class StockForecastingDistributedPharmaDetail(
    var storageId: Long? = null,
    var pharmaId: Long? = null,
    var pharmaName: String? = null,
    var unitId: Long? = null,
    var unitName: String? = null,
    var batchNumber: String? = null,
    var pricePurchase: BigDecimal? = null,
    var priceCost: BigDecimal? = null,
    //Số lượng điều chuyển
    //Sau khi phân lô sẽ chính là số lượng điều chuyển
    var quantity: Double? = null,
    //Số lượng dự trù
    var forecastQuantity: Double? = null,
    var expireDate: LocalDateTime? = null,
    //Tồn kho
    var stockAmount: Int? = null,
    var quantityApproved: Int? = null,
    //Định mức
    var stockBase: Int? = null,
)
