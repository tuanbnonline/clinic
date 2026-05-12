package vn.vietlife.pharmaservice.business.stockForecasting.dto.request

import jakarta.validation.constraints.NotNull
import vn.vietlife.core.constant.pharma.StockForecastingTotalStatus
import java.util.*

data class SatelliteSummaryRequest(
    var forecastingTotalId: UUID? = null,
    @field:NotNull
    var storageId: UUID? = null,
    @field:NotNull
    var periodId: UUID? = null,
    @field:NotNull
    var pharmaTypeId: UUID? = null,
    var status: StockForecastingTotalStatus? = null,
    var summary: MutableList<SummaryPharma> = mutableListOf(),
    var details: MutableList<DetailPharma> = mutableListOf(),

    var forecastChildIds: MutableList<UUID> = mutableListOf(),

    )

data class SummaryPharma(
    var pharmaId: UUID? = null,
    var unitId: UUID? = null,
    var forecastQuantity: Long? = null,
    var approvedQuantity: Long? = null,
)

data class DetailPharma(
    var pharmaId: UUID,
    var unitId: UUID? = null,
    var forecastQuantity: Double? = null,
    var approvedQuantity: Double? = null,
    var stockForecastId: UUID,
)
