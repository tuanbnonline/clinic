package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.util.*

@Entity
@Table(schema = "hms", name = "promotion_service")
class PromotionService(
    @Id
    @GeneratedValue
    var id: UUID? = null,
    var programId: UUID? = null,
    var serviceGroupId: UUID? = null,
    var serviceId: UUID? = null,
    var discountRate: Double? = null,
    var discountValue: BigDecimal? = null,
)