package vn.vietlife.paymentservice.business.payment.dto.request.fee

import java.math.BigDecimal

data class FeeModel(
    val totalPayment: BigDecimal?,
    val advance: BigDecimal?,
    val isCombo: Boolean = false,
    val applicablePackage: Long?,
    val discount: BigDecimal?,
    val moneyPay: BigDecimal?,
    val isGuarantee: Boolean = false,
    val warrantyCompany: Long?,
    val patientPay: BigDecimal?,
    val remaining: BigDecimal?,
    val paymentMethodId: Long?,
    val discountId: Long?,
    val patientId: Long?,
    val registerId: Long?,
    val discountType: Int?,
    val revenueType: String?,
    val comboId: Long?,
    val patientPaymentAmount: BigDecimal?,
    val patientLeftover: BigDecimal?,
) {
}