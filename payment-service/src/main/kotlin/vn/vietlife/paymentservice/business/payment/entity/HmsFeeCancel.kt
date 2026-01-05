package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.utils.abac.ResourceDef
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

@ResourceDef(code = "FEE_CANCEL", name = "Phiếu hủy viện phí")
@Entity
@Table(schema = "hms", name = "fee_cancel")
class HmsFeeCancel(
    var patientId: UUID? = null,
    var registerId: UUID? = null,
    var cancelNo: String? = null,
    var typeCancel: UUID? = null,
    var feeCancel: BigDecimal? = null,
    var feeCancelReason: UUID? = null,
    var feeCancelRef: UUID? = null,
    var feeCancelNo: String? = null,
    var employeeId: UUID? = null,
    var feeCancelTime: LocalDateTime? = null,
    var note: String? = null,
) : HmsFee()