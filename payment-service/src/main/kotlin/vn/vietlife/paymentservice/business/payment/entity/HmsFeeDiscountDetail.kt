package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.math.BigDecimal
import java.util.*

@Entity
@Table(schema = "hms", name = "fee_discount_detail")
class HmsFeeDiscountDetail(

    var discountId: UUID? = null,
    var discountNo: String? = null,
    var discountItem: UUID? = null,
    var discount: BigDecimal? = null,
    var costBefore: BigDecimal? = null,
    var costAfter: BigDecimal? = null,
) : HmsFee()