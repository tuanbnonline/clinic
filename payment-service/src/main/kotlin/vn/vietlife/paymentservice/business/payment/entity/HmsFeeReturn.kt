package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.utils.abac.ResourceDef
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

@ResourceDef(code = "FEE_RETURN", name = "Phiếu hoàn viện phí")
@Entity
@Table(schema = "hms", name = "fee_return")
class HmsFeeReturn(
    var patientId: UUID? = null,
    var registerId: UUID? = null,
    var serviceComboCustomerId: UUID? = null,
    var returnNo: String? = null,
    var typeReturn: UUID? = null,
    var feeReturn: BigDecimal? = null,
    var feeReturnReason: UUID? = null,
    var feeReturnMethod: UUID? = null,
    var feeReturnRef: UUID? = null,
    var feeReturnNo: String? = null,
    var employeeId: UUID? = null,
    var feeReturnTime: LocalDateTime? = null,
) : HmsFee()
