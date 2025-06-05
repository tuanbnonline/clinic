package vn.vietlife.paymentservice.business.payment.dto.request

data class FeeDiscountRequestDTO(
    val discountReason: String?,
    val discountType: Long?,
    val discountTotal: String?,
    val discountMethod: Long? = null,
    val amount: Long? = null,
    val discountRefNo: String?,
    val description: String?,
    val patientId: Long?,
    val registerId: Long?,
)