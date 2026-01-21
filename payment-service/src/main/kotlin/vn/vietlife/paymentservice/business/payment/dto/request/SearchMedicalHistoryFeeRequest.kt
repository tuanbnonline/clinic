package vn.vietlife.paymentservice.business.payment.dto.request

import java.util.*

data class SearchMedicalHistoryFeeRequest(
    var registerId: UUID,
    var keyword: String? = null,
)
