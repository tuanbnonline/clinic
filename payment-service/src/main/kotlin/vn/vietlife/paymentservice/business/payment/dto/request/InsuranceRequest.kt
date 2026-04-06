package vn.vietlife.paymentservice.business.payment.dto.request

import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

data class InsuranceRequest(
    val patientId: UUID? = null,
    val registerId: UUID? = null,
    val insuranceId: UUID? = null,
    val serviceInsuranceId: UUID? = null,
    val lstServiceInsuranceDetailRequest: List<ServiceInsuranceDetailRequest>
) {
}

data class ServiceInsuranceDetailRequest(
    val registerId: UUID? = null,
    val registerServiceId: UUID? = null,
    val serviceId: UUID? = null,
    val insuranceRate: BigDecimal? = null,
    val insuranceAmount: BigDecimal? = null,
) {}

data class ServiceInsuranceSearchModel(
    var registerCode: String?,
    var patientName: String?,
    var gender: UUID?,
    var fromDateOfBirth: LocalDate? = null,
    var toDateOfBirth: LocalDate? = null,
    var fromDatePayment: LocalDate? = null,
    var toDatePayment: LocalDate? = null,
)

data class InsurancePaymentSearchModel(
    var registerCode: String?,
    var patientName: String?,
    var gender: UUID?,
    var fromDateOfBirth: LocalDate? = null,
    var toDateOfBirth: LocalDate? = null,
    var fromDatePayment: LocalDate? = null,
    var toDatePayment: LocalDate? = null,
    var status: Boolean? = null,
)