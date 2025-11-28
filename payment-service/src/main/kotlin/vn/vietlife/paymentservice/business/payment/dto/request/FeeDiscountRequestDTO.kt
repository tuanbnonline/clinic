package vn.vietlife.paymentservice.business.payment.dto.request

import vn.vietlife.core.constant.payment.DiscountReasonCode
import java.math.BigDecimal
import java.util.*

data class FeeDiscountRequestDTO(
    val discountReason: UUID?,
    val discountType: Int?,
    val discountTotal: BigDecimal?,
    val discountMethod: Int?,
    val discountAmount: BigDecimal?,
    val description: String?,
    val patientId: UUID?,
    val registerId: UUID?,
    val discountRef: UUID?,
    val discountRefNo: String?,
    val discountReasonName: String?,
    val discountReasonCode: DiscountReasonCode?,
)