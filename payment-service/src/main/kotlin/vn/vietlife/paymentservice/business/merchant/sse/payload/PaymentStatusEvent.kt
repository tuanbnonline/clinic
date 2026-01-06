package vn.vietlife.paymentservice.business.merchant.sse.payload

data class PaymentStatusEvent(
    val transactionId: String? = null,
    val status: Boolean? = null,
    val paidAmount: Long? = null,
)
