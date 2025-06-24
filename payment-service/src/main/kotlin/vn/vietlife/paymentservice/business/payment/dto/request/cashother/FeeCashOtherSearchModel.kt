package vn.vietlife.paymentservice.business.payment.dto.request.cashother

data class FeeCashOtherSearchModel(
    val code: String? = null,
    val employee: String? = null,
    val fromDate: String? = null,
    val toDate: String? = null,
) {
}