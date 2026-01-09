package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.InvoiceHeaderStatusEnumType
import vn.vietlife.core.constant.payment.InvoiceHeaderStatus
import vn.vietlife.paymentservice.business.payment.constant.CURRENCY_VND
import vn.vietlife.paymentservice.business.payment.constant.INVOICE_TYPE_ADD_VALUE
import vn.vietlife.paymentservice.business.payment.constant.PAYMENT_METHOD
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.feign.dto.request.payment.IInvoiceHeader
import vn.vietlife.utils.feign.dto.request.payment.InvoiceHeaderFeignRequest
import vn.vietlife.utils.number.addMC
import vn.vietlife.utils.number.subtractMC
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

@ResourceDef(code = "INVOICE_HEADER", name = "Danh sách cấp hóa đơn")
@Entity
@Table(schema = "hms", name = "invoice_header")
class InvoiceHeader(

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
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
    @Type(InvoiceHeaderStatusEnumType::class)
    @Column(columnDefinition = "hms.invoice_header_status")
    override var status: InvoiceHeaderStatus? = null,
    override var note: String? = null,
) : BaseEntity(), IInvoiceHeader {
    constructor(feignRequest: InvoiceHeaderFeignRequest) : this(
        id = feignRequest.id,
        invoiceType = feignRequest.invoiceType ?: INVOICE_TYPE_ADD_VALUE,
        invoiceNumber = feignRequest.invoiceNumber,
        seriesId = feignRequest.seriesId,
        invoiceSerial = feignRequest.invoiceSerial,
        invoicePattern = feignRequest.invoicePattern ?: "1",
        eInvoiceId = feignRequest.eInvoiceId,
        issueDate = feignRequest.issueDate,
        currency = feignRequest.currency ?: CURRENCY_VND,
        exchangeRate = feignRequest.exchangeRate ?: BigDecimal.ONE,
        paymentMethod = feignRequest.paymentMethod ?: PAYMENT_METHOD,
        sellerTaxCode = feignRequest.sellerTaxCode,
        sellerName = feignRequest.sellerName,
        sellerAddress = feignRequest.sellerAddress,
        sellerPhone = feignRequest.sellerPhone,
        sellerBankAccount = feignRequest.sellerBankAccount,
        sellerEmail = feignRequest.sellerEmail,
        buyerTaxCode = feignRequest.buyerTaxCode,
        buyerName = feignRequest.buyerName,
        buyerCompany = feignRequest.buyerCompany,
        buyerAddress = feignRequest.buyerAddress,
        buyerPhone = feignRequest.buyerPhone,
        buyerBank = feignRequest.buyerBank,
        buyerBankAccount = feignRequest.buyerBankAccount,
        buyerEmail = feignRequest.buyerEmail,
        buyerRepresentative = feignRequest.buyerRepresentative,
        buyerCitizenIdNumber = feignRequest.buyerCitizenIdNumber,
        receiverName = feignRequest.receiverName,
        receiverAddress = feignRequest.receiverAddress,
        receiverPhone = feignRequest.receiverPhone,
        receiverEmail = feignRequest.receiverEmail,
        subTotalAmount = feignRequest.subTotalAmount,
        totalVatAmount = feignRequest.totalVatAmount,
        discountAmount = feignRequest.discountAmount,
        grandTotal = feignRequest.grandTotal,
        amountInWords = feignRequest.amountInWords,
        status = feignRequest.status ?: InvoiceHeaderStatus.DRAFT,
        note = feignRequest.note,
    ) {
    }

    private fun calculateGrandTotal(
        subTotal: BigDecimal?,
        vat: BigDecimal?,
        discount: BigDecimal?,
    ): BigDecimal {
        return (subTotal ?: BigDecimal.ZERO)
            .addMC(vat ?: BigDecimal.ZERO)
            .subtractMC(discount ?: BigDecimal.ZERO)
            .coerceAtLeast(BigDecimal.ZERO)
    }
}
