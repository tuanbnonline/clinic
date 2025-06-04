package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "hms_fee_return")
class HmsFeeReturn(

    var returnNo: String? = null,
    var typeReturn: Long? = null,
    var feeReturn: BigDecimal? = null,
    var feeReturnReason: String? = null,
    var feeReturnRef: Long? = null,
    var feeReturnNo: String? = null,
    var employeeId: Long? = null,
    var feeReturnTime: LocalDateTime? = null,
) : HmsFee() {
}
