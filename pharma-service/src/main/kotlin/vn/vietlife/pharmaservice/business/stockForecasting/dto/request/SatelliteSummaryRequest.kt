package vn.vietlife.pharmaservice.business.stockForecasting.dto.request

import vn.vietlife.core.constant.pharma.StockForecastingTotalStatus

data class SatelliteSummaryRequest(
    var forecastingTotalId: Long? = null,
    var storageId: Long? = null,
    var periodId: Long? = null,
    var pharmaTypeId: Long? = null,
    var status: StockForecastingTotalStatus? = null,
    var summary: MutableList<SummaryPharma> = mutableListOf(),

    var forecastChildIds: MutableList<Long> = mutableListOf(),

    )

data class SummaryPharma(
    var pharmaId: Long? = null,
    var unitId: Long? = null,
    var forecastQuantity: Long? = null,
    var approveQuantity: Long? = null,

    )
