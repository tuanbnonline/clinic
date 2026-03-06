package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.*
import java.util.*

@Entity
@Table(schema = "hms", name = "payment_promotion_detail")
class PaymentPromotionDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var paymentItemId: UUID? = null,
    var promotionId: UUID? = null,
    var appliedDiscountPercent: Double? = null,
    var discountAmount: Double? = null,
)