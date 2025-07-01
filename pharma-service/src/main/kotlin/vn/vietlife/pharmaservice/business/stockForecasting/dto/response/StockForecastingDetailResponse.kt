package vn.vietlife.pharmaservice.business.stockForecasting.dto.response

import vn.vietlife.pharmaservice.business.stockForecasting.entity.StockForecastingDetail
import java.time.LocalDateTime

data class StockForecastingDetailResponse(
    var id: Long? = null,
    var stockForecastingId: Long? = null,
    var pharmaId: Long? = null,
    var unitId: Long? = null,
    var planning: Int? = null,
    var quantity: Int? = null,
    var stockAmount: Int? = null,
    var stockBase: Int? = null,
    var usedQuantity: Int? = null,
    var quantityApproved: Int? = null,
    var createdAt: LocalDateTime? = null,
    var createdBy: String? = null,
    var lastUpdatedAt: LocalDateTime? = null,
    var lastUpdatedBy: String? = null,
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
        quantityApproved = sfd.quantityApproved,
        createdAt = sfd.createdAt,
        createdBy = sfd.createdBy,
        lastUpdatedAt = sfd.lastUpdatedAt,
        lastUpdatedBy = sfd.lastUpdatedBy,
    )
}