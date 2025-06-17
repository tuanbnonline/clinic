package vn.vietlife.paymentservice.business.payment.dto.request

import java.math.BigDecimal

data class FeeReturnRequest(
    val typeReturn: Long?,
    val feeReturn: BigDecimal?,
    val feeReturnReason: Long?,
    val feeReturnRef: Long?,
    val feeReturnNo: String?,
    val patientId: Long?,
    val registerId: Long?,
) {
}