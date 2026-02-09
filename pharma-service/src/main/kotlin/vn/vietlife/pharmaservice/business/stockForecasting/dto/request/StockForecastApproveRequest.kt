package vn.vietlife.pharmaservice.business.stockForecasting.dto.request

import java.util.*

data class StockForecastApproveRequest(
    val items: List<StockForecastApproveItem> = emptyList(),
)

data class StockForecastApproveItem(
    val stockForecastDetailId: UUID,
    val approvedQuantity: Double,
)
