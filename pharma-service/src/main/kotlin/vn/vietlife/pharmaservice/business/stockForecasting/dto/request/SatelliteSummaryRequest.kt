package vn.vietlife.pharmaservice.business.stockForecasting.dto.request

data class SatelliteSummaryRequest(
    var forecastingTotalId: Long? = null,
    var storageId: Long? = null,
    var periodId: Long? = null,
    var pharmaTypeId: Long? = null,

    var summary: List<SummaryPharma> = emptyList(),

    var forecastChildIds: List<Long> = emptyList(),

    )

data class SummaryPharma(
    var pharmaId: Long? = null,
    var unitId: Long? = null,
    var forecastQuantity: Long? = null,
    var approveQuantity: Long? = null,

    )
