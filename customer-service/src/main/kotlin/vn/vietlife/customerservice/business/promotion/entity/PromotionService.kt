package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal

@Entity
@Table(name = "promotion_service")
class PromotionService(
    @Id
    @GeneratedValue
    var id: Long? = null,
    var programId: Long? = null,
    var serviceGroupId: Long? = null,
    var serviceId: Long? = null,
    var discountRate: Double? = null,
    var discountValue: BigDecimal? = null,
)