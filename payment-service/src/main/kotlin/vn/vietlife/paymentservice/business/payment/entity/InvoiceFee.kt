package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(schema = "hms", name = "invoice_fee")
class InvoiceFee(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var siteId: UUID? = null,
    var feeId: UUID? = null,
    var invoiceId: UUID? = null,
) : BaseEntity() {
}