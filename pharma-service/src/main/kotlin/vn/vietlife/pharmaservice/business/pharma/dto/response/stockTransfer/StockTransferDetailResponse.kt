package vn.vietlife.pharmaservice.business.pharma.dto.response.stockTransfer

import vn.vietlife.pharmaservice.business.constant.StockDocumentStatus
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockTransferDetailItemProjection
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument

//Chi tiết phiếu điều chuyển
data class StockTransferDetailResponse(
    override var storageOutId: Long? = null,
    override var storageInId: Long? = null,
    override var deliveryPersonId: Long? = null,
    override var deliveryPerson: String? = null,
    override var goodsReceiverId: Long? = null,
    override var goodsReceiver: String? = null,
    override var pharmaTypeId: Long? = null,
    override var stockOutForecasts: Boolean? = false,
    override var stockDocumentRef: Long? = null,
    override var status: StockDocumentStatus? = StockDocumentStatus.DRAFT,
    var transferItems: List<StockTransferDetailItemProjection> = emptyList(),
) : StockDocument() {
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