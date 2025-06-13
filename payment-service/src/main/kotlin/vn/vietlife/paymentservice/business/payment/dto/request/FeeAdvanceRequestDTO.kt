package vn.vietlife.paymentservice.business.payment.dto.request

import java.math.BigDecimal

data class FeeAdvanceRequestDTO(
    val expense: String?,
    val patientAdvance: BigDecimal? = null,
    val feeAdvanceType: Long?,
    val feeAdvance: BigDecimal? = null,
    val patientId: Long? = null,
    val registerId: Long? = null
)