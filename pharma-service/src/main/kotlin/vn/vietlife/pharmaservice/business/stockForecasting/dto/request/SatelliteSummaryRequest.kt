package vn.vietlife.pharmaservice.business.stockForecasting.dto.request

import vn.vietlife.core.constant.pharma.StockForecastingTotalStatus
import java.util.*

data class SatelliteSummaryRequest(
    var forecastingTotalId: UUID? = null,
    var storageId: UUID? = null,
    var periodId: UUID? = null,
    var pharmaTypeId: UUID? = null,
    var status: StockForecastingTotalStatus? = null,
    var summary: MutableList<SummaryPharma> = mutableListOf(),

    var forecastChildIds: MutableList<UUID> = mutableListOf(),

    )

data class SummaryPharma(
    var pharmaId: UUID? = null,
    var unitId: UUID? = null,
    var forecastQuantity: Long? = null,
    var approveQuantity: Long? = null,

    )
