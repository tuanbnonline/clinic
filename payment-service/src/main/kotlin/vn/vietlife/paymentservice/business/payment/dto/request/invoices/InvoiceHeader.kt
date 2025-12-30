package vn.vietlife.paymentservice.business.payment.dto.request.invoices


import vn.vietlife.core.constant.payment.InvoiceHeaderStatus
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

data class InvoiceHeaderSearchModel(
    var invoiceNumber: String? = null,
    var symbol: String? = null,
    var fromDate: LocalDateTime? = null,
    var toDate: LocalDateTime? = null,
    var createdBy: String? = null,
    var status: InvoiceHeaderStatus? = null,
) {
}

data class InvoiceRequestModel(
    var invoiceHeader: InvoiceHeaderRequestModel,
    var lstInvoiceDetailModel: List<InvoiceDetailModel>
) {
}

data class InvoiceHeaderRequestModel(
    var lstFeeIds: List<UUID?>,
    var invoiceType: UUID? = null,
    var invoiceTypeCode: String? = null,
    var invoiceSeriesSymbol: String? = null,
    var symbol: String? = null,
    var invoiceNumber: String? = null,
    var invoiceDate: LocalDate? = null,
    var buyerCompany: String? = null,
    var buyerTaxCode: String? = null,
    var buyerAddress: String? = null,
    var buyerRepresentative: String? = null,
    var buyerName: String? = null,
    var buyerEmail: String? = null,
    var buyerBank: String? = null,
    var buyerBankAccount: String? = null,
    var buyerPhone: String? = null,
    var buyerCitizenIdNumber: String? = null,
    var receiverName: String? = null,
    var receiverAddress: String? = null,
    var receiverPhone: String? = null,
    var receiverEmail: String? = null,
    var currency: String? = null,
    var exchangeRate: BigDecimal? = null,
    var paymentMethod: UUID? = null,
    var note: String? = null,

    var invoiceSerial: UUID? = null,
    var invoicePattern: String? = null,
    var eInvoiceId: UUID? = null,
    var issueDate: LocalDateTime? = null,
    var sellerTaxCode: String? = null,
    var sellerName: String? = null,
    var sellerAddress: String? = null,
    var sellerPhone: String? = null,
    var sellerBankAccount: String? = null,
    var sellerEmail: String? = null,

//    var subTotalAmount: BigDecimal? = null,
//    var totalVatAmount: BigDecimal? = null,
//    var discountAmount: BigDecimal? = null,
//    var grandTotal: BigDecimal? = null,
//    var amountInWords: String? = null,
//    var status: InvoiceHeaderStatus? = null,
) {
}

data class InvoiceDetailModel(
    var serviceName: String? = null,
    var serviceCode: String? = null,
    var serviceId: UUID? = null,

    var itemName: String? = null,
    var itemCode: String? = null,
    var itemId: UUID? = null,
    var unit: String? = null,
    var quantity: Long? = null,
    var price: BigDecimal? = null,
    var intoMoney: BigDecimal? = null,
    var tax: BigDecimal? = null,
    var taxValue: BigDecimal? = null,
    var taxOrNot: Boolean? = null,
    var discount: BigDecimal? = null,
)