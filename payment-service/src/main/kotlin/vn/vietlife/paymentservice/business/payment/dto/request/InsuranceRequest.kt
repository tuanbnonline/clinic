package vn.vietlife.paymentservice.business.payment.dto.request

import java.math.BigDecimal
import java.util.UUID

data class InsuranceRequest(
    val patientId: UUID? = null,
    val registerId: UUID? = null,
    val lstServiceInsuranceDetailRequest: List<ServiceInsuranceDetailRequest>
) {
}

data class ServiceInsuranceDetailRequest(
    val registerId: UUID? = null,
    val registerServiceId: UUID? = null,
    val serviceId: UUID? = null,
    val insuranceRate: BigDecimal? = null,
    val insuranceAmount: BigDecimal? = null,
) {

}