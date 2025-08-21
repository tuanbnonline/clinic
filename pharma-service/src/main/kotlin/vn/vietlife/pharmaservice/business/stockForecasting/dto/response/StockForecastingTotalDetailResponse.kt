package vn.vietlife.pharmaservice.business.stockForecasting.dto.response

import vn.vietlife.core.constant.pharma.StockForecastingTotalStatus
import vn.vietlife.pharmaservice.business.stockForecasting.entity.StockForecasting
import java.util.*

data class StockForecastingTotalDetailResponse(
    var forecastingTotalId: UUID? = null,
    var storageId: UUID? = null,
    var periodId: UUID? = null,
    var pharmaTypeId: UUID? = null,
    var status: StockForecastingTotalStatus? = null,
    var forecastChildren: List<StockForecasting> = emptyList(),
    var summary: List<SummaryPharmaProjection> = emptyList(),
)

interface SummaryPharmaProjection {
    fun getPharmaId(): UUID?
    fun getPharmaCode(): String?
    fun getPharmaName(): String?
    fun getUnitId(): UUID?
    fun getUnitName(): String?
    fun getForecastQuantity(): Long?
    fun getApproveQuantity(): Long?
}
