package vn.vietlife.pharmaservice.business.stockForecasting.dto.response

import vn.vietlife.core.constant.pharma.StockForecastStatus
import vn.vietlife.pharmaservice.business.stockForecasting.entity.StockForecasting
import java.time.LocalDate
import java.time.LocalTime
import java.util.*

data class StockForecastingResponse(
    var id: UUID? = null,
    var code: String? = null,
    var stockPeriodId: UUID? = null,
    var stockPeriodValue: String? = null,
    var date: LocalDate? = null,
    var time: LocalTime? = null,
    var purposeId: UUID? = null,
    var storageOrder: UUID? = null,
    var storageOrderName: String? = null,
    var storageRequested: UUID? = null,
    var storageRequestedName: String? = null,
    var employeeOrder: UUID? = null,
    var employeeOrderName: String? = null,
    var pharmaType: UUID? = null,
    var pharmaTypeName: String? = null,
    var status: StockForecastStatus? = null,
    var suggestionDate: LocalDate? = null,
    var approveId: UUID? = null,
    var approveName: String? = null,
    var approveDate: LocalDate? = null,
    var approveTime: LocalTime? = null,
    var note: String? = null,
    var isActive: Boolean? = null,
    var isDeleted: Boolean? = null,
    var supplierId: UUID? = null,
    var supplierName: String? = null,
    var details: MutableList<StockForecastingDetailProjection> = mutableListOf(),
) {
    constructor(sf: StockForecasting) : this(
        id = sf.id,
        code = sf.code,
        stockPeriodId = sf.stockPeriodId,
        date = sf.date,
        time = sf.time,
        purposeId = sf.purposeId,
        storageOrder = sf.storageOrder,
        employeeOrder = sf.employeeOrder,
        pharmaType = sf.pharmaType,
        approveId = sf.approveId,
        approveName = sf.approveName,
        approveDate = sf.approveDate,
        approveTime = sf.approveTime,
        note = sf.note,
        isActive = sf.isActive,
        isDeleted = sf.isDeleted,
    )
}