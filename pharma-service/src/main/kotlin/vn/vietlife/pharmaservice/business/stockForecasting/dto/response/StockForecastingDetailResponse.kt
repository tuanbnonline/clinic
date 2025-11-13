package vn.vietlife.pharmaservice.business.stockForecasting.dto.response

import vn.vietlife.pharmaservice.business.stockForecasting.entity.StockForecastingDetail
import java.util.*

data class StockForecastingDetailResponse(
    var id: UUID? = null,
    var stockForecastingId: UUID? = null,
    var pharmaId: UUID? = null,
    var unitId: UUID? = null,
    var planning: Double? = null,
    var quantity: Double? = null,
    var stockAmount: Double? = null,
    var stockBase: Double? = null,
    var usedQuantity: Double? = null,
    var quantityApproved: Double? = null,
) {
    constructor(sfd: StockForecastingDetail) : this(
        id = sfd.id,
        stockForecastingId = sfd.stockForecastingId,
        pharmaId = sfd.pharmaId,
        unitId = sfd.unitId,
        planning = sfd.planning,
        quantity = sfd.quantity,
        stockAmount = sfd.stockAmount,
        stockBase = sfd.stockBase,
        usedQuantity = sfd.usedQuantity,
        quantityApproved = sfd.quantityApproved
    )
}