package vn.vietlife.paymentservice.business.payment.dto.response

interface FeeResponse {
    val feeId: Long?
    val feeNumber: String?
}

interface FeeDetailResponse {
    val feeId: Long?
    val feeDetailId: Long?
    val serviceName: String?
}

interface FeeResponseSearchDataModel {
    val pId: Long?
    val registerCode: String?
    val customerName: String?
    val dateOfBirth: String?
    val transactionDate: String?
    val transactionType: String?
    val amount: String?
    val voteNumber: String?
    val employee: String?
}