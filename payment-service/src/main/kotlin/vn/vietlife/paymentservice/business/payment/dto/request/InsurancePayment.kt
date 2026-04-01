package vn.vietlife.paymentservice.business.payment.dto.request

import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

data class InsurancePaymentRequest(
    val insurancePaymentId: UUID? = null,
    val registerCode: String? = null,
    val patientName: String? = null,
    val paymentDate: LocalDateTime? = null,
    val paymentMethod: UUID? = null,
    val note: String? = null,
    val amountNeedToPay: BigDecimal? = null,
    val paidAmount: BigDecimal? = null,
)