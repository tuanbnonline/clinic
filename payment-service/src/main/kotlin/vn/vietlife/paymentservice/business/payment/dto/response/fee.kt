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