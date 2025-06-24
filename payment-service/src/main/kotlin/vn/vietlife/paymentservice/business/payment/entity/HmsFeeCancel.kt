package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "hms_fee_cancel")
class HmsFeeCancel(
    var patientId: Long? = null,
    var registerId: Long? = null,
    var cancelNo: String? = null,
    var typeCancel: Long? = null,
    var feeCancel: BigDecimal? = null,
    var feeCancelReason: Long? = null,
    var feeCancelRef: Long? = null,
    var feeCancelNo: String? = null,
    var employeeId: Long? = null,
    var feeCancelTime: LocalDateTime? = null,
    var note: String? = null,
) : HmsFee() {
}