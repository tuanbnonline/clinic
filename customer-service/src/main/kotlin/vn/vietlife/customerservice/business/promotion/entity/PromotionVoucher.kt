package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.*
import java.util.*

@Entity
@Table(schema = "hms", name = "promotion_voucher")
class PromotionVoucher(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var programId: UUID? = null,
    var voucherId: UUID? = null,
)