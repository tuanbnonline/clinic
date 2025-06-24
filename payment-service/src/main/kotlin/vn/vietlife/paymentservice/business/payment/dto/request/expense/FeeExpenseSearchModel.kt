package vn.vietlife.paymentservice.business.payment.dto.request.expense

data class FeeExpenseSearchModel(
    val code: String? = null,
    val employee: String? = null,
    val expenseFromDate: String? = null,
    val expenseToDate: String? = null,
) {
}
