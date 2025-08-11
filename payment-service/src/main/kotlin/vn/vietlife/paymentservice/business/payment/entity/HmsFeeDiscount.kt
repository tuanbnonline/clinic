package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(name = "hms_fee_discount")
class HmsFeeDiscount(

    var patientId: UUID? = null,
    var registerId: UUID? = null,
    var payId: UUID? = null,
    var discountNo: String? = null,
    var discountType: Int? = null,
    var discountMethod: Int? = null,
    var discountReason: UUID? = null,
    var discountRef: UUID? = null,
    var discountRefNo: String? = null,
    var discountTotal: BigDecimal? = null,
    var description: String? = null,
    var employeeId: UUID? = null,
    var feeDiscountTime: LocalDateTime? = null
) : HmsFee() {
}