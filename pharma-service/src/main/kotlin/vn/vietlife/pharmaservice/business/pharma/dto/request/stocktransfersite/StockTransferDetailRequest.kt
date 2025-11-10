package vn.vietlife.pharmaservice.business.pharma.dto.request.stocktransfersite

import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import java.util.*

//Chi tiết phiếu điều chuyển
data class StockTransferSiteDetailRequest(
    @field:NotNull
    var storageOutId: UUID,
    @field:NotNull
    var storageInId: UUID,
    @field:NotNull
    var deliveryPersonId: UUID? = null,
    val deliveryPerson: String? = null,
    val goodsReceiverId: UUID? = null,
    val goodsReceiver: String? = null,
    val pharmaTypeId: UUID? = null,
    val stockOutForecasts: Boolean? = false,
    val stockOutRequests: Boolean? = false,
    val stockDocumentRef: UUID? = null,
    val status: StockDocumentStatus? = StockDocumentStatus.DRAFT,
    val transferItems: List<StockTransferSiteItemRequest> = emptyList(),
) {
    fun toStockDocument(): StockDocument {
        return StockDocument(
            storageOutId = storageOutId,
            storageInId = storageInId,
            deliveryPersonId = deliveryPersonId,
            deliveryPerson = deliveryPerson,
            goodsReceiverId = goodsReceiverId,
            goodsReceiver = goodsReceiver,
            pharmaTypeId = pharmaTypeId,
            stockOutForecasts = stockOutForecasts,
            stockOutRequests = stockOutRequests,
            stockDocumentRef = stockDocumentRef,
            status = status,
        )
    }
}

data class StockTransferSiteItemRequest(
    val id: UUID? = null,
    @field:NotNull
    var pharmaId: UUID,
    val unitId: UUID? = null,
    @field:NotNull
    @field:Min(0)
    var quantity: Double,
    val batchNumber: String? = null,
)