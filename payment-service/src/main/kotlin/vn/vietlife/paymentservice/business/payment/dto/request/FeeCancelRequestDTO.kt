package vn.vietlife.paymentservice.business.payment.dto.request

data class FeeCancelRequestDTO(
    val feeNumber: Long?,
    val feeNumberNo: String?,
    val cancelItem: List<Long>? = null,
    val feeCancel: String? = null,
    val feeCancelReason: Long? = null,
    val employeeId: Long? = null,
    val note: String? = null,
)