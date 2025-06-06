package vn.vietlife.paymentservice.business.payment.dto.response

import java.time.LocalDate

data class PaymentWaitingResponseDTO(
    var id: Long? = null,
    var customerCode: String? = null,
    var registerCode: String? = null,
    var customerName: Int? = null,
    var yearOfBirth: LocalDate? = null,
    var requestType: Int? = null,
    var amountWaiting: Int? = null,
    var receptionDate: LocalDate? = null,
    var revenueType: String? = null,
)