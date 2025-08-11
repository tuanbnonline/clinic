package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "hms_fee_discount")
class HmsFeeDiscount(

    var patientId: Long? = null,
    var registerId: Long? = null,
    var payId: Long? = null,
    var discountNo: String? = null,
    var discountType: Int? = null,
    var discountMethod: Int? = null,
    var discountReason: Long? = null,
    var discountRef: Long? = null,
    var discountRefNo: String? = null,
    var discountTotal: BigDecimal? = null,
    var description: String? = null,
    var employeeId: Long? = null,
    var feeDiscountTime: LocalDateTime? = null
) : HmsFee() {
}