package vn.vietlife.paymentservice.business.payment.dto.request.expense

import java.time.LocalDate

data class FeeExpenseSearchModel(
    val code: String? = null,
    val employee: String? = null,
    val expenseFromDate: String? = null,
    val expenseToDate: String? = null,
    var dateFrom: LocalDate? = null,
    var dateTo: LocalDate? = null
)
