package vn.vietlife.paymentservice.business.payment.dto.request

import java.util.*

data class FeeCancelRequestDTO(
    val feeNumber: UUID?,
    val feeNumberNo: String?,
    val cancelItem: List<UUID>? = null,
    val feeCancel: String? = null,
    val typeCancel: UUID? = null,
    val feeCancelReason: UUID? = null,
    val employeeId: UUID? = null,
    val note: String? = null,
)