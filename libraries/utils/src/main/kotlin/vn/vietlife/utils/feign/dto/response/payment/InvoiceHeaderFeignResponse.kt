package vn.vietlife.utils.feign.dto.response.payment

import vn.vietlife.core.constant.payment.InvoiceHeaderStatus
import vn.vietlife.utils.feign.dto.request.payment.IInvoiceHeader
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

data class InvoiceHeaderFeignResponse(
    override var id: UUID? = null,
    override var invoiceType: String? = null,
    override var invoiceNumber: String? = null,
    override var seriesId: UUID? = null,
    override var invoiceSerial: String? = null,
    override var invoicePattern: String? = null,
    override var eInvoiceId: UUID? = null,
    override var issueDate: LocalDateTime? = null,
    override var currency: String? = null,
    override var exchangeRate: BigDecimal? = null,
    override var paymentMethod: String? = null,
    override var sellerTaxCode: String? = null,
    override var sellerName: String? = null,
    override var sellerAddress: String? = null,
    override var sellerPhone: String? = null,
    override var sellerBankAccount: String? = null,
    override var sellerEmail: String? = null,
    override var buyerTaxCode: String? = null,
    override var buyerName: String? = null,
    override var buyerCompany: String? = null,
    override var buyerAddress: String? = null,
    override var buyerPhone: String? = null,
    override var buyerBank: String? = null,
    override var buyerBankAccount: String? = null,
    override var buyerEmail: String? = null,
    override var buyerRepresentative: String? = null,
    override var buyerCitizenIdNumber: String? = null,
    override var receiverName: String? = null,
    override var receiverAddress: String? = null,
    override var receiverPhone: String? = null,
    override var receiverEmail: String? = null,
    override var subTotalAmount: BigDecimal? = null,
    override var totalVatAmount: BigDecimal? = null,
    override var discountAmount: BigDecimal? = null,
    override var grandTotal: BigDecimal? = null,
    override var amountInWords: String? = null,
    override var status: InvoiceHeaderStatus? = null,
    override var note: String? = null,
) : IInvoiceHeader
