package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.*
import java.math.BigDecimal
import java.util.*

@Entity
@Table(schema = "hms", name = "invoice_detail")
class InvoiceDetail(

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var invoiceId: UUID? = null,
    var itemId: UUID? = null,
    var itemCode: String? = null,
    var itemName: String? = null,
    var unit: String? = null,
    var quantity: Long? = null,
    var price: BigDecimal? = null,
    var amount: BigDecimal? = null,
    var vatRate: BigDecimal? = null,
    var vatAmount: BigDecimal? = null,
    var discount: BigDecimal? = null,
    var totalLineAmount: BigDecimal? = null,
)