package vn.vietlife.pharmaservice.business.pharma.dto.request.stockTransfer

import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument

//Chi tiết phiếu điều chuyển
data class StockTransferDetailRequest(
    val storageOutId: Long? = null,
    val storageInId: Long? = null,
    val deliveryPersonId: Long? = null,
    val deliveryPerson: String? = null,
    val goodsReceiverId: Long? = null,
    val goodsReceiver: String? = null,
    val pharmaTypeId: Long? = null,
    val stockOutForecasts: Boolean? = false,
    val stockDocumentRef: Long? = null,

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
            stockDocumentRef = stockDocumentRef,
        )
    }
}

data class StockTransferItemRequest(
    val pharmaId: Long? = null,
    val unitId: Long? = null,
    val quantity: Int? = null,
)