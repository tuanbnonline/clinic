package vn.vietlife.paymentservice.business.payment.dto.request.fee

import java.math.BigDecimal

data class ServiceComBoCustomerRequest(
    val totalPayment: BigDecimal?,
    val advance: BigDecimal?,
    val isPackage: Boolean? = false,
    val applicablePackage: Long?,
    val discount: BigDecimal?,
    val moneyPay: BigDecimal?,
    val isGuarantee: Boolean? = false,
    val warrantyCompany: Long?,
    val patientPay: BigDecimal?,
    val remaining: BigDecimal?,
    val paymentMethodId: Long?,
    val patientId: Long?,
    val serviceComboCustomerId: Long?,
    val comboId: Long?,
) {
}