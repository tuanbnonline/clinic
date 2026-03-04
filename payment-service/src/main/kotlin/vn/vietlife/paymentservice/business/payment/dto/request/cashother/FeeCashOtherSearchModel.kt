package vn.vietlife.paymentservice.business.payment.dto.request.cashother

import java.time.LocalDate

data class FeeCashOtherSearchModel(
    val code: String? = null,
    val employee: String? = null,
    val fromDate: String? = null,
    val toDate: String? = null,
    val dateFrom: LocalDate? = null,
    val dateTo: LocalDate? = null
)