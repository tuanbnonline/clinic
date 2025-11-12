package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.InvoiceHeaderStatusEnumType
import vn.vietlife.core.constant.payment.InvoiceHeaderStatus
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(name = "invoice_header")
class InvoiceHeader(

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    @Enumerated(EnumType.STRING)
    var invoiceType: InvoiceType? = null,
    var invoiceNumber: String? = null,
    var invoiceSerial: UUID? = null,
    var invoicePattern: String? = null,
    var eInvoiceId: UUID? = null,
    var issueDate: LocalDateTime? = null,
    var currency: String? = null,
    var exchangeRate: BigDecimal? = null,
    var paymentMethod: UUID? = null,
    var sellerTaxCode: String? = null,
    var sellerName: String? = null,
    var sellerAddress: String? = null,
    var sellerPhone: String? = null,
    var sellerBankAccount: String? = null,
    var sellerEmail: String? = null,
    var buyerTaxCode: String? = null,
    var buyerName: String? = null,
    var buyerAddress: String? = null,
    var buyerPhone: String? = null,
    var buyerBank: String? = null,
    var buyerBankAccount: String? = null,
    var buyerEmail: String? = null,
    var buyerRepresentative: String? = null,
    var buyerCitizenIdNumber: String? = null,
    var receiverName: String? = null,
    var receiverAddress: String? = null,
    var receiverPhone: String? = null,
    var receiverEmail: String? = null,
    var subTotalAmount: BigDecimal? = null,
    var totalVatAmount: BigDecimal? = null,
    var discountAmount: BigDecimal? = null,
    var grandTotal: BigDecimal? = null,
    var amountInWords: String? = null,
    @Type(InvoiceHeaderStatusEnumType::class)
    @Column(columnDefinition = "hms.invoice_header_status")
    var status: InvoiceHeaderStatus? = null,
    var note: String? = null,
) : BaseEntity()

enum class InvoiceType(val value: String) {
    ADDED_VALUE("Giá trị gia tăng"),
    SELL("Bán hàng"),
    SALE_PUBLIC_ASSETS("Bán tài sản công"),
    SALE_NATIONAL_RESERVE("Bán hàng dữ trữ quốc gia"),
    ELECTRONIC_WAREHOUSE_RELEASE("Chứng từ điện tử xuất kho"),
    OTHER("Khác");
    companion object {
        fun toMap(): Map<String, String> {
            return InvoiceType.entries.associate { it.name to it.value }
        }
    }

}