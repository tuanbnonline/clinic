package vn.vietlife.pharmaservice.business.pharma.dto.response.stockSupplier

import vn.vietlife.pharmaservice.business.constant.StockDocumentStatus
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockSupplierDetailItemProjection
import java.math.BigDecimal
import java.time.LocalDate

//Chi tiết phiếu điều chuyển
data class StockSupplierDetailResponse(
    var id: Long? = null,
    var code: String? = null,
    var num: String? = null,
    //Ngày trả
    var date: LocalDate? = null,
    var invoiceNum: String? = null,
    var series: String? = null,
    var pharmaResourceId: Long? = null,
    var primaryStockDocument: String? = null,
    var primaryStockDocumentDate: LocalDate? = null,
    var supplierId: Long? = null,
    var deliveryPersonId: Long? = null,
    var deliveryPerson: String? = null,

    var value: BigDecimal? = null,
    var paymentValue: BigDecimal? = null,

    var storageInId: Long? = null,
    var storageInName: String? = null,
    var goodsReceiverId: Long? = null,
    var goodsReceiverName: String? = null,
    var checkerId: Long? = null,
    var checkerName: String? = null,
    var approverId: Long? = null,
    var approverName: String? = null,

    var currencyId: Long? = null,
    var paymentMethodId: Long? = null,
    var pharmaTypeId: Long? = null,

    var note: String? = null,

    var status: StockDocumentStatus? = null,
    var items: List<StockSupplierDetailItemProjection> = emptyList(),
)
