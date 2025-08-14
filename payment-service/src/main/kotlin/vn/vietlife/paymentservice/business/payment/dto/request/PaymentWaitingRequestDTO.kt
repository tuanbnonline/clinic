package vn.vietlife.paymentservice.business.payment.dto.request

import java.time.LocalDate
import java.util.*

data class PaymentWaitingRequestDTO(
    val customerCode: String?,
    val registerCode: String?,
    val customerName: String?,
    val acceptFromDate: LocalDate? = null,
    val acceptToDate: LocalDate? = null,
    val revenueType: String?,
    val requestType: UUID?,
)