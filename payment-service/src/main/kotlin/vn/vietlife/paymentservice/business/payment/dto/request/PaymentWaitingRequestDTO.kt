package vn.vietlife.paymentservice.business.payment.dto.request

import java.time.LocalDate
import java.time.LocalTime

data class PaymentWaitingRequestDTO(
    val customerCode: String?,
    val registerCode: String?,
    val customerName: String?,
    val acceptFromDate: LocalTime?,
    val acceptToDate: LocalTime?,
    val revenueType: String?,
    val requestType: Long?,
)