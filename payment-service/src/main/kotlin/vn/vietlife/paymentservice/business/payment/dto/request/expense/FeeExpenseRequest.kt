package vn.vietlife.paymentservice.business.payment.dto.request.expense

import java.math.BigDecimal
import java.time.LocalDate

data class FeeExpenseRequest(
    val type: String?,
    val reasonId: Long?,
    val total: BigDecimal?,
    val receivedId: Long?,
    val receivedName: String?,
    val employee: String?,
    val date: LocalDate?,
    val note: String?,
) {
}