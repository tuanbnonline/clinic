package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "hms_fee_advance")
class HmsFeeAdvance(

    var advanceNo: String? = null,
    var feeAdvance: BigDecimal? = null,
    var feeAdvanceReason: Long? = null,
    var feeAdvanceStatus: Boolean? = null,
    var feeAdvanceRef: Long? = null,
    var feeAdvanceNo: String? = null,
    var employeeId: Long? = null,
    var feeAdvanceTime: LocalDateTime? = null,
    var patientId: Long? = null,
    var registerId: Long? = null
) : HmsFee() {
}