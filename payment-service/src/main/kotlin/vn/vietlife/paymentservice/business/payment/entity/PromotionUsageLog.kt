package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(schema = "hms", name = "promotion_usage_log")
class PromotionUsageLog(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var promotionId: UUID? = null,
    var customerId: UUID? = null,
    var refId: UUID? = null,
    var invoiceId: UUID? = null,
    var invoiceValue: BigDecimal? = null,
    var discount: BigDecimal? = null,
    var date: LocalDateTime? = null,
    var voucherSerial: String? = null,
    var membershipSerial: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
)