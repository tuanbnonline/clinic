package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.time.LocalDateTime

@Entity
@Table(name = "hms_fee_advance")
class HmsFeeAdvance(

    var advanceNo: String? = null,
    var feeAdvance: Number? = null,
    var feeAdvanceReason: Long? = null,
    var feeAdvanceStatus: Boolean? = null,
    var feeAdvanceRef: Long? = null,
    var feeAdvanceNo: String? = null,
    var employeeId: Long? = null,
    var feeAdvanceTime: LocalDateTime? = null
) : HmsFee() {
}