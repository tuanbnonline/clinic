package vn.vietlife.paymentservice.business.payment.dto.request

import java.math.BigDecimal

data class FeeDiscountRequestDTO(
    val discountReason: Long?,
    val discountType: Int?,
    val discountTotal: BigDecimal?,
    val discountMethod: Int?,
    val discountAmount: BigDecimal?,
    val description: String?,
    val patientId: Long?,
    val registerId: Long?,
    val discountRef: Long?,
    val discountRefNo: String?,
)