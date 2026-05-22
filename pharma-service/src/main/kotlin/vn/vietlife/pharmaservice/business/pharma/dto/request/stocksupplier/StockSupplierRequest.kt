package vn.vietlife.pharmaservice.business.pharma.dto.request.stocksupplier

import jakarta.validation.Valid
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.core.constant.pharma.StockDocumentType
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class StockSupplierRequest(
//    var code: String? = null,
    var num: String? = null,
    @field:NotNull(message = "Ngày chứng từ không được để trống")
    var date: LocalDate? = null,
    var type: StockDocumentType? = null,
    @field:NotNull(message = "Kho nhận không được để trống")
    var storageInId: UUID? = null,
//    @field:NotNull
    var pharmaTypeId: UUID? = null,
    var status: StockDocumentStatus? = StockDocumentStatus.DRAFT,
    var pharmaResourceId: UUID? = null,
    @field:NotNull(message = "Số hóa đơn không được để trống")
    var invoiceNum: String? = null,
    var invoiceDate: LocalDate? = null,
    var timePayment: LocalDate? = null,
    var series: String? = null,
    var primaryStockDocument: String? = null,
    var primaryStockDocumentDate: LocalDate? = null,
    @field:NotNull(message = "Nhà cung cấp không được để trống")
    var supplierId: UUID? = null,
    var deliveryPersonId: UUID? = null,
    var deliveryPerson: String? = null,
    var value: BigDecimal? = null,
    var paymentValue: BigDecimal? = null,

    var goodsReceiverId: UUID? = null,
    var goodsReceiver: String? = null,
    @field:NotNull
    var checkerId: UUID? = null,
    var checkerName: String? = null,
    var approverId: UUID? = null,
    var approverName: String? = null,
    var currencyId: UUID? = null,
    var paymentMethodId: UUID? = null,
    var note: String? = null,
    @field:NotNull
    var purposeId: UUID? = null,
    var stockDocumentRef: UUID? = null,
    var storageOutId: UUID? = null,
    @field:Valid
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
            invoiceDate = this.invoiceDate,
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
            purposeId = this.purposeId,
            stockDocumentRef = this.stockDocumentRef,
            storageOutId = this.storageOutId
        )
    }
}

data class StockSupplierDetailRequest(
    var pharmaId: UUID? = null,
    var pharmaCode: String? = null,
    var pharmaName: String? = null,
    var unitId: UUID? = null,
    var pharmaResourceId: UUID? = null,
    var quantity: Long? = null,
    @field:NotNull(message = "Số lô không được để trống")
    var batchNumber: String? = null,
    var expireDate: LocalDate? = null,
    var importNumber: String? = null,
    var registerNumber: String? = null,
    //Don gia mua
    @field:NotNull(message = "Đơn giá mua không được để trống")
    @field:Min(value = 0)
    var pricePurchase: BigDecimal? = null,
    var priceSell: BigDecimal? = null,
    //Ty le thue
    @field:NotNull(message = "Tỷ lệ thuế VAT không được để trống")
    @field:Min(value = 0)
    @field:Max(value = 100)
    var vatRate: Double? = null,

    //Tỷ lệ thuế suất khác
    var otherTaxRate: Double? = null,

    )