package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.*

@Entity
@Table(name = "hms_fee_discount_detail")
class HmsFeeDiscountDetail(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var discountId: Long? = null,
    var discountNo: String? = null,
    var discountItem: Long? = null,
    var discount: Number? = null,
    var costBefore: Number? = null,
    var costAfter: Number? = null
) {
}