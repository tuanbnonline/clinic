package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.util.*

@Entity
@Table(schema = "hms", name = "promotion_pharma")
class PromotionPharma(
    @Id
    @GeneratedValue
    var id: UUID? = null,
    var programId: UUID? = null,
    var pharmaGroupId: UUID? = null,
    var pharmaId: UUID? = null,
    var discountRate: Double? = null,
)