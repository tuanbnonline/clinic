package vn.vietlife.paymentservice.business.payment.dto.request

import java.math.BigDecimal
import java.util.*

data class FeeReturnRequest(
    val typeReturn: UUID?,
    val feeReturn: BigDecimal?,
    val feeReturnReason: UUID?,
    val feeReturnRef: UUID?,
    val feeReturnNo: String?,
    val patientId: UUID?,
    val registerId: UUID?,
    val serviceComboCustomerId: UUID?,
    val codeTypeReturn: String?,
    val feeReturnMethod: UUID?,
)