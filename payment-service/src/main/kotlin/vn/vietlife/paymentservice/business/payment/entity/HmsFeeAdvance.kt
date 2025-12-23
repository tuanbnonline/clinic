package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.sercurity.resource.ResourceDef
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

@ResourceDef(code = "FEE_ADVANCE", name = "Phiếu tạm ứng")
@Entity
@Table(schema = "hms", name = "fee_advance")
class HmsFeeAdvance(

    var advanceNo: String? = null,
    var feeAdvance: BigDecimal? = null,
    var feeAdvanceReason: UUID? = null,
    var feeAdvanceStatus: Boolean? = null,
    var feeAdvanceRef: UUID? = null,
    var feeAdvanceNo: String? = null,
    var employeeId: UUID? = null,
    var feeAdvanceTime: LocalDateTime? = null,
    var patientId: UUID? = null,
    var registerId: UUID? = null,
    var serviceComboCustomerId: UUID? = null,

    ) : HmsFee()