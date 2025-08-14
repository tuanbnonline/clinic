package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(name = "promotion_usage_log")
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
)