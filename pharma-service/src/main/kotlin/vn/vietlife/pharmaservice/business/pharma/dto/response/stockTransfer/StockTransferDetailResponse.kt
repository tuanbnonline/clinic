package vn.vietlife.pharmaservice.business.pharma.dto.response.stockTransfer

import vn.vietlife.pharmaservice.business.constant.StockDocumentStatus
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockTransferDetailItemProjection
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument

//Chi tiết phiếu điều chuyển
data class StockTransferDetailResponse(
    var storageOutId: Long? = null,
    var storageInId: Long? = null,
    var deliveryPersonId: Long? = null,
    var deliveryPerson: String? = null,
    var goodsReceiverId: Long? = null,
    var goodsReceiver: String? = null,
    var pharmaTypeId: Long? = null,
    var stockOutForecasts: Boolean? = false,
    var stockDocumentRef: Long? = null,
    var status: StockDocumentStatus? = StockDocumentStatus.DRAFT,
    var transferItems: List<StockTransferDetailItemProjection> = emptyList(),
) {
    constructor(sd: StockDocument) : this(
        storageOutId = sd.storageOutId,
        storageInId = sd.storageInId,
        deliveryPersonId = sd.deliveryPersonId,
        deliveryPerson = sd.deliveryPerson,
        goodsReceiverId = sd.goodsReceiverId,
        goodsReceiver = sd.goodsReceiver,
        pharmaTypeId = sd.pharmaTypeId,
        stockOutForecasts = sd.stockOutForecasts,
        stockDocumentRef = sd.stockDocumentRef,
        status = sd.status,
    )
}

data class StockTransferItemRequest(
    val id: Long? = null,
    val pharmaId: Long? = null,
    val unitId: Long? = null,
    val quantity: Int? = null,
)