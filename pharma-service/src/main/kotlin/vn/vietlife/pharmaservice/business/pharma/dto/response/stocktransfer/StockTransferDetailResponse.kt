package vn.vietlife.pharmaservice.business.pharma.dto.response.stocktransfer

import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockTransferDetailItemProjection
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import java.util.*

//Chi tiết phiếu điều chuyển
data class StockTransferDetailResponse(
    override var storageOutId: UUID? = null,
    override var storageInId: UUID? = null,
    override var deliveryPersonId: UUID? = null,
    override var deliveryPerson: String? = null,
    override var goodsReceiverId: UUID? = null,
    override var goodsReceiver: String? = null,
    override var pharmaTypeId: UUID? = null,
    override var stockOutForecasts: Boolean? = false,
    override var stockDocumentRef: UUID? = null,
    var stockDocumentRefCode: String? = null,
    override var status: StockDocumentStatus? = StockDocumentStatus.DRAFT,
    var transferItems: List<StockTransferItemResponse> = emptyList(),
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

data class StockTransferItemResponse(
    var id: UUID? = null,
    var pharmaId: UUID? = null,
    var pharmaName: String? = null,
    var unitId: UUID? = null,
    var unitName: String? = null,
    var stockAmountIn: Double? = null,
    var stockAmountOut: Double? = null,
    var requestQuantity: Double? = null,
    var forecastQuantity: Double? = null,
    var quantity: Double? = null,
    //So luong duyet la so luong cua du tru/linh duyet
    var quantityApproved: Double? = null,
    var details: List<StockTransferDetailItemProjection> = emptyList(),
)