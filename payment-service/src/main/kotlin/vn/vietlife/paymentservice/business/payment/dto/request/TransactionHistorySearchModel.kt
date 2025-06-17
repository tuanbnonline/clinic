package vn.vietlife.paymentservice.business.payment.dto.request

data class TransactionHistorySearchModel(
    val cashierShift: String?,
    val patientCode: String,
    val registerCode: String,
    val customerName: String,
    val keywords: String,
    val receptionDate: String,
    val type: String,
    val typePayment: String,
    val typeTransaction: String,
    val voteNumber: String,
    val employee: String,
    val transactionDate: String,
) {
}