package vn.vietlife.paymentservice.business.payment.dto.response

import java.math.BigDecimal


data class RegisterServiceResponseDTO(
    val serviceId: Long? = null,
    val serviceName: String? = null,
    val priceType: String? = null,
    val isCombo: Boolean? = null,
    val price: BigDecimal? = null,
    val quantity: Long? = null,
    val intoMoney: BigDecimal? = null,
    val discount: BigDecimal? = null,
    val costAfter: BigDecimal? = null,
    val status: Long? = null,
    val registerId: Long? = null,
    val patientId: Long? = null,
    val registerCode: String? = null,
    val registerType: Long? = null,
    val paymentMethodId: Long? = null,
    val revenueType: String? = null,
    val discountDetailId: Long? = null,
) {
}