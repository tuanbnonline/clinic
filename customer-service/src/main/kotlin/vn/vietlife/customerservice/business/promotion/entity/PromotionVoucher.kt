package vn.vietlife.customerservice.business.promotion.entity

import jakarta.persistence.*

@Entity
@Table(name = "promotion_voucher")
class PromotionVoucher(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var programId: Long? = null,
    var voucherCode: String? = null,
)