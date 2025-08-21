package vn.vietlife.paymentservice.business.payment.dto.request

import java.time.LocalDate
import java.util.*

data class PaymentWaitingRequestDTO(
    var customerCode: String?,
    var registerCode: String?,
    var customerName: String?,
    var acceptFromDate: LocalDate? = null,
    var acceptToDate: LocalDate? = null,
    var revenueType: String?,
    var requestType: UUID?,
)