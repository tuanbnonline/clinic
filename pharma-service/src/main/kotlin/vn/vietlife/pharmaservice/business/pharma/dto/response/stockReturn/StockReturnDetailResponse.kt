package vn.vietlife.pharmaservice.business.pharma.dto.response.stockReturn

import vn.vietlife.pharmaservice.business.constant.StockDocumentStatus
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockReturnItemProjection
import java.math.BigDecimal
import java.time.LocalDate

//Chi tiết phiếu điều chuyển
data class StockReturnDetailResponse(
    var id: Long? = null,
    var code: String? = null,
    var num: String? = null,
    //Ngày trả
    var date: LocalDate? = null,
    var invoiceNum: String? = null,
    var series: String? = null,
    var value: BigDecimal? = null,
    var paymentValue: BigDecimal? = null,
    var vatRate: Double? = null,
    var vatValue: BigDecimal? = null,
    var otherTaxRate: Double? = null,
    var otherTaxValue: BigDecimal? = null,

    var storageInId: Long? = null,
    var storageInName: String? = null,
    var goodsReceiverId: Long? = null,
    var goodsReceiverName: String? = null,

    var returnPersonId: Long? = null,
    var returnPersonName: String? = null,
    var stockDocumentRef: Long? = null,

    var status: StockDocumentStatus? = null,
    var returnItems: List<StockReturnItemProjection> = emptyList(),
)
