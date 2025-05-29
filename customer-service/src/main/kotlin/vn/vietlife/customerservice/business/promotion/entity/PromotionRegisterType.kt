package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.*

@Entity
@Table(name = "promotion_register_type")
class PromotionRegisterType(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var programId: Long? = null,
    var priceType: Long? = null,
    var registerType: Long? = null,
) {
}