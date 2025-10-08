package vn.vietlife.pharmaservice.business.pharma.dto.request


import vn.vietlife.core.constant.StockDocPurpose
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.pharmaservice.business.constant.StockDocumentType
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class StockDocumentRequestDTO(
    var code: String? = null,
    var num: String? = null,
    var date: LocalDate? = null,
    var type: StockDocumentType? = null,
    var purposeId: UUID? = null,
    var purposeCode: StockDocPurpose? = null,
    var storageOutId: UUID? = null,
    var deliveryPersonId: UUID? = null,
    var deliveryPerson: String? = null,
    var storageInId: UUID? = null,
    var goodsReceiverId: UUID? = null,
    var goodsReceiver: String? = null,
    var checkerId: UUID? = null,
    var checkerName: String? = null,
    var approverId: UUID? = null,
    var approverName: String? = null,
    var series: String? = null,
    var invoiceNum: String? = null,
    var value: BigDecimal? = null,
    var paymentValue: BigDecimal? = null,
    var vatRate: Double? = null,
    var vatValue: BigDecimal? = null,
    var otherTaxRate: Double? = null,
    var otherTaxValue: BigDecimal? = null,
    var discountRate: Double? = null,
    var discountValue: BigDecimal? = null,
    var currencyId: UUID? = null,
    var primaryStockDocument: String? = null,
    var primaryStockDocumentDate: LocalDate? = null,
    var supplierId: UUID? = null,
    var paymentMethodId: UUID? = null,
    var pharmaResourceId: UUID? = null,
    var patientId: UUID? = null,
    var registerId: UUID? = null,
    var medicalReportId: UUID? = null,
    var textDescription: String? = null,
    var customerId: UUID? = null,
    var customerName: String? = null,
    var customerPhone: String? = null,
    var customerGender: UUID? = null,
    var customerDob: LocalDate? = null,
    var customerAddId: UUID? = null,
    var customerAddText: String? = null,
    var customerFulladd: String? = null,
    var status: StockDocumentStatus? = null,
    var isReceived: Boolean? = true,
    var pharmaRequisition: Long? = null,
    var note: String? = null,
    var isActive: Boolean? = true,
)
