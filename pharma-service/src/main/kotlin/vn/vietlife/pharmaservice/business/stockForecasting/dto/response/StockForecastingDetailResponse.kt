package vn.vietlife.pharmaservice.business.stockForecasting.dto.response

import vn.vietlife.pharmaservice.business.stockForecasting.entity.StockForecastingDetail
import java.util.*

data class StockForecastingDetailResponse(
    var id: UUID? = null,
    var stockForecastingId: UUID? = null,
    var pharmaId: UUID? = null,
    var unitId: UUID? = null,
    var planning: Int? = null,
    var quantity: Int? = null,
    var stockAmount: Int? = null,
    var stockBase: Int? = null,
    var usedQuantity: Int? = null,
    var quantityApproved: Int? = null,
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