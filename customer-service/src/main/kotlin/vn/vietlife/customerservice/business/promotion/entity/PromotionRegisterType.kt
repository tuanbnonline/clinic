package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.*
import java.util.*

@Entity
@Table(schema = "hms", name = "promotion_register_type")
class PromotionRegisterType(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var programId: UUID? = null,
    var priceType: UUID? = null,
    var registerType: UUID? = null,
)