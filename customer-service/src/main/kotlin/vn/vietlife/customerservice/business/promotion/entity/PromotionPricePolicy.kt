package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.*

@Entity
@Table(name = "promotion_price_policy")
class PromotionPricePolicy(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var programId: Long? = null,
    var pricePolicyId: Long? = null,
    var priceType: Long? = null,
    var registerType: Long? = null,
) {
}