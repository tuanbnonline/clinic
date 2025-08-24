package vn.vietlife.paymentservice.business.payment.dto.request.expense

import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class FeeExpenseRequest(
    val type: String?,
    val reasonId: UUID?,
    val total: BigDecimal?,
    val receivedId: UUID?,
    val receivedName: String?,
    val employee: String?,
    val date: LocalDate?,
    val note: String?,
) {
}