package vn.vietlife.paymentservice.business.payment.dto.request

import java.time.LocalDate

data class PaymentWaitingRequestDTO(
    var customerCode: String? = null,
    var registerCode: String? = null,
    var customerName: String? = null,
    var acceptFromDate: LocalDate? = null,
    var acceptToDate: LocalDate? = null,
    var revenueType: String? = null,
    var requestType: Long? = null,
)