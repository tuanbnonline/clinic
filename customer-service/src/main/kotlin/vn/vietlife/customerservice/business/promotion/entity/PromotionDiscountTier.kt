package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.*
import java.util.*

@Entity
@Table(schema = "hms", name = "promotion_discount_tier")
class PromotionDiscountTier(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var promotionId: UUID? = null,
    var serviceGroupId: UUID? = null,
    var pharmaGroupId: UUID? = null,
    var fromItemIndex: Int = 1,
    var toItemIndex: Int = 1,
    var discountPercent: Double = 0.0,
)
