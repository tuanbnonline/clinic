package vn.vietlife.paymentservice.business.payment.dto.request

import java.math.BigDecimal
import java.util.*

data class FeeAdvanceRequestDTO(
    val expense: String?,
    val patientAdvance: BigDecimal? = null,
    val feeAdvanceReason: UUID?,
    val feeAdvance: BigDecimal? = null,
    val patientId: UUID? = null,
    val registerId: UUID? = null,
    val serviceComboCustomerId: UUID? = null,
)