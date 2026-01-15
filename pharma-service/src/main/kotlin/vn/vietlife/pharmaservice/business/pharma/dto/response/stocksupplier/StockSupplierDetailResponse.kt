package vn.vietlife.pharmaservice.business.pharma.dto.response.stocksupplier

import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockSupplierDetailItemProjection
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class StockSupplierDetailResponse(
    var id: UUID? = null,
    var code: String? = null,
    var num: String? = null,
    //Ngày trả
    var date: LocalDate? = null,
    var invoiceNum: String? = null,
    var series: String? = null,
    var pharmaResourceId: UUID? = null,
    var primaryStockDocument: String? = null,
    var primaryStockDocumentDate: LocalDate? = null,
    var supplierId: UUID? = null,
    var deliveryPersonId: UUID? = null,
    var deliveryPerson: String? = null,

    var value: BigDecimal? = null,
    var paymentValue: BigDecimal? = null,

    var storageInId: UUID? = null,
    var storageInName: String? = null,
    var goodsReceiverId: UUID? = null,
    var goodsReceiverName: String? = null,
    var checkerId: UUID? = null,
    var checkerName: String? = null,
    var approverId: UUID? = null,
    var approverName: String? = null,

    var currencyId: UUID? = null,
    var paymentMethodId: UUID? = null,
    var pharmaTypeId: UUID? = null,

    var note: String? = null,

    var status: StockDocumentStatus? = null,

    var purposeId: UUID? = null,
    var stockDocumentRef: UUID? = null,
    var stockDocumentRefCode: String? = null,
    var storageOutId: UUID? = null,
    var storageOutName: String? = null,
    var invoiceDate: LocalDate? = null,
    var timePayment: LocalDate? = null,
    var items: List<StockSupplierDetailItemProjection> = emptyList(),
)
