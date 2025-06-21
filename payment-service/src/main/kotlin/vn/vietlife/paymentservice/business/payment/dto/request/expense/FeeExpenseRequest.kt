package vn.vietlife.paymentservice.business.payment.dto.request.expense

import java.math.BigDecimal
import java.time.LocalDate

data class FeeExpenseRequest(
    val expense: Long?,
    val reasonId: Long?,
    val total: BigDecimal?,
    val receivedId: Long?,
    val receivedName: String?,
    val employee: Long?,
    val date: LocalDate?,
    val note: String?,
) {
}