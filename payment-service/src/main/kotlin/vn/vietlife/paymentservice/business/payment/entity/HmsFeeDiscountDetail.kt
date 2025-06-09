package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.*
import java.math.BigDecimal

@Entity
@Table(name = "hms_fee_discount_detail")
class HmsFeeDiscountDetail(

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: String? = null,

    var discountId: Long? = null,
    var discountNo: String? = null,
    var discountItem: Long? = null,
    var discount: BigDecimal? = null,
    var costBefore: BigDecimal? = null,
    var costAfter: BigDecimal? = null
) {
}