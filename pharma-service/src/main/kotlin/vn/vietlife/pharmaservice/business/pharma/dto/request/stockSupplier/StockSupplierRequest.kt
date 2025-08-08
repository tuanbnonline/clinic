package vn.vietlife.pharmaservice.business.pharma.dto.request.stockSupplier

import jakarta.validation.constraints.NotNull
import vn.vietlife.pharmaservice.business.constant.StockDocumentStatus
import vn.vietlife.pharmaservice.business.constant.StockDocumentType
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import java.math.BigDecimal
import java.time.LocalDate

data class StockSupplierRequest(
//    var code: String? = null,
    var num: String? = null,
    var date: LocalDate? = null,
    var type: StockDocumentType? = null,
    @field:NotNull
    var storageInId: Long? = null,
    @field:NotNull
    var pharmaTypeId: Long? = null,
    var status: StockDocumentStatus? = StockDocumentStatus.DRAFT,
    var pharmaResourceId: Long? = null,
    var invoiceNum: String? = null,
    var series: String? = null,
    var primaryStockDocument: String? = null,
    var primaryStockDocumentDate: LocalDate? = null,

    var supplierId: Long? = null,
    var deliveryPersonId: Long? = null,
    var deliveryPerson: String? = null,
    var value: BigDecimal? = null,
    var paymentValue: BigDecimal? = null,

    var goodsReceiverId: Long? = null,
    var goodsReceiver: String? = null,
    var checkerId: Long? = null,
    var checkerName: String? = null,
    var approverId: Long? = null,
    var approverName: String? = null,
    var currencyId: Long? = null,
    var paymentMethodId: Long? = null,
    var note: String? = null,

    var stockSupplierDetails: List<StockSupplierDetailRequest> = emptyList(),

    ) {
    fun toStockDocument(): StockDocument {
        return StockDocument(
//            code = this.code,
            num = this.num,
            date = this.date,
            storageInId = this.storageInId,
            pharmaTypeId = this.pharmaTypeId,
            status = this.status,
            pharmaResourceId = this.pharmaResourceId,
            invoiceNum = this.invoiceNum,
            series = this.series,
            primaryStockDocument = this.primaryStockDocument,
            primaryStockDocumentDate = this.primaryStockDocumentDate,
            supplierId = this.supplierId,
            deliveryPersonId = this.deliveryPersonId,
            deliveryPerson = this.deliveryPerson,
            value = this.value,
            paymentValue = this.paymentValue,
            goodsReceiverId = this.goodsReceiverId,
            goodsReceiver = this.goodsReceiver,
            checkerId = this.checkerId,
            checkerName = this.checkerName,
            approverId = this.approverId,
            approverName = this.approverName,
            currencyId = this.currencyId,
            paymentMethodId = this.paymentMethodId,
            note = this.note,
        )
    }
}

data class StockSupplierDetailRequest(
    var pharmaId: Long? = null,
    var pharmaCode: String? = null,
    var pharmaName: String? = null,
    var unitId: Long? = null,
    var pharmaResourceId: Long? = null,
    var quantity: Long? = null,
    var batchNumber: String? = null,
    var expireDate: LocalDate? = null,
    var importNumber: String? = null,

    var registerNumber: String? = null,
    //Don gia mua
    var pricePurchase: BigDecimal? = null,
    //Ty le thue
    var vatRate: Double? = null,

    //Tỷ lệ thuế suất khác
    var otherTaxRate: Double? = null,

    )