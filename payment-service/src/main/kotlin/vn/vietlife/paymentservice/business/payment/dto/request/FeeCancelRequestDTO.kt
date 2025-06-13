package vn.vietlife.paymentservice.business.payment.dto.request

import java.math.BigDecimal

data class FeeCancelRequestDTO (
    val feeNumber: Long?,
    val service: Long?,
    val amountCancel: BigDecimal? = null,
    val reasonCancel: Long? = null,
    val employeeId: Long? = null,
    val note: String? = null
)