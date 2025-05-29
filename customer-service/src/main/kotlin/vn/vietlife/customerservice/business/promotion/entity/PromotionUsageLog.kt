package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "promotion_usage_log")
class PromotionUsageLog(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var promotionId: Long? = null,
    var customerId: Long? = null,
    var refId: Long? = null,
    var invoiceId: Long? = null,
    var invoiceValue: BigDecimal? = null,
    var discount: BigDecimal? = null,
    var date: LocalDateTime? = null,
    var voucherSerial: String? = null,
    var membershipSerial: String? = null,
)