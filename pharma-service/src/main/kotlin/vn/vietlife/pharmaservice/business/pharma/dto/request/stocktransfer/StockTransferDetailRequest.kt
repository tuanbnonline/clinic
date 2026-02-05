package vn.vietlife.pharmaservice.business.pharma.dto.request.stocktransfer

import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import java.util.*

//Chi tiết phiếu điều chuyển
data class StockTransferDetailRequest(
    @field:NotNull
    val storageOutId: UUID,
    @field:NotNull
    val storageInId: UUID,
    @field:NotNull
    val deliveryPersonId: UUID? = null,
    val deliveryPerson: String? = null,
    val goodsReceiverId: UUID? = null,
    val goodsReceiver: String? = null,
    val pharmaTypeId: UUID? = null,
    val stockOutForecasts: Boolean? = false,
    val stockOutRequests: Boolean? = false,
    val stockDocumentRef: UUID? = null,
    val status: StockDocumentStatus? = StockDocumentStatus.DRAFT,
    @field:Size(max = 1)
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
    val id: UUID? = null,
    @field:NotNull
    var pharmaId: UUID,
    val unitId: UUID? = null,
    @field:NotNull
    @field:Min(0)
    var quantity: Double,
//    val batchNumber: String? = null,
//    var docRef: UUID? = null,
//    var docReceiptId: UUID,
)