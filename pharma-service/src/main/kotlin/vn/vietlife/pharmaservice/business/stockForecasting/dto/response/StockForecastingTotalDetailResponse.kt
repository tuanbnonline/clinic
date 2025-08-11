package vn.vietlife.pharmaservice.business.stockForecasting.dto.response

import vn.vietlife.core.constant.pharma.StockForecastingTotalStatus
import vn.vietlife.pharmaservice.business.stockForecasting.entity.StockForecasting

data class StockForecastingTotalDetailResponse(
    var forecastingTotalId: Long? = null,
    var storageId: Long? = null,
    var periodId: Long? = null,
    var pharmaTypeId: Long? = null,
    var status: StockForecastingTotalStatus? = null,
    var forecastChildren: List<StockForecasting> = emptyList(),
    var summary: List<SummaryPharmaProjection> = emptyList(),
)

interface SummaryPharmaProjection {
    fun getPharmaId(): Long?
    fun getPharmaCode(): String?
    fun getPharmaName(): String?
    fun getUnitId(): Long?
    fun getUnitName(): String?
    fun getForecastQuantity(): Long?
    fun getApproveQuantity(): Long?
}
