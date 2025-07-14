package vn.vietlife.pharmaservice.business.pharma.dto.request.stockTransfer

import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull
import vn.vietlife.pharmaservice.business.constant.StockDocumentStatus
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument

//Chi tiết phiếu điều chuyển
data class StockTransferDetailRequest(
    @field:NotNull
    val storageOutId: Long,
    @field:NotNull
    val storageInId: Long,
    @field:NotNull
    val deliveryPersonId: Long? = null,
    val deliveryPerson: String? = null,
    val goodsReceiverId: Long? = null,
    val goodsReceiver: String? = null,
    val pharmaTypeId: Long? = null,
    val stockOutForecasts: Boolean? = false,
    val stockOutRequests: Boolean? = false,
    val stockDocumentRef: Long? = null,
    val status: StockDocumentStatus? = StockDocumentStatus.DRAFT,
    val transferItems: List<StockTransferItemRequest> = emptyList(),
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

data class StockTransferItemRequest(
    val id: Long? = null,
    @field:NotNull
    val pharmaId: Long,
    val unitId: Long? = null,
    @field:NotNull
    @field:Min(0)
    val quantity: Double,
    val batchNumber: String? = null
)