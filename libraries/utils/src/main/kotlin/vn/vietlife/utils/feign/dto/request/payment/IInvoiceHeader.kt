package vn.vietlife.utils.feign.dto.request.payment

import vn.vietlife.core.constant.payment.InvoiceHeaderStatus
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

interface IInvoiceHeader {
    var id: UUID?
    var invoiceType: String?
    var invoiceNumber: String?
    var seriesId: UUID?
    var invoiceSerial: String?
    var invoicePattern: String?
    var eInvoiceId: UUID?
    var issueDate: LocalDateTime?
    var currency: String?
    var exchangeRate: BigDecimal?
    var paymentMethod: String?
    var sellerTaxCode: String?
    var sellerName: String?
    var sellerAddress: String?
    var sellerPhone: String?
    var sellerBankAccount: String?
    var sellerEmail: String?
    var buyerTaxCode: String?
    var buyerName: String?
    var buyerCompany: String?
    var buyerAddress: String?
    var buyerPhone: String?
    var buyerBank: String?
    var buyerBankAccount: String?
    var buyerEmail: String?
    var buyerRepresentative: String?
    var buyerCitizenIdNumber: String?
    var receiverName: String?
    var receiverAddress: String?
    var receiverPhone: String?
    var receiverEmail: String?
    var subTotalAmount: BigDecimal?
    var totalVatAmount: BigDecimal?
    var discountAmount: BigDecimal?
    var grandTotal: BigDecimal?
    var amountInWords: String?
    var status: InvoiceHeaderStatus?
    var note: String?
}