package vn.vietlife.paymentservice.business.payment.dto.request

data class FeeDiscountRequestDTO(
    val discountReason: String?,
    val discountType: String?,
    val discountTotal: String?,
    val discountMethod: Long? = null,
    val amount: Long? = null,
    val discountRefNo: String?,
    val description: String?,
    val customerCode: String?,
    val registerId: Long?,
)