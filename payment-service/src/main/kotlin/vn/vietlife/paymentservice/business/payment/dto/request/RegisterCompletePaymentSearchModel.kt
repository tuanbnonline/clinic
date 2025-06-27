package vn.vietlife.paymentservice.business.payment.dto.request

import java.time.LocalDate

data class RegisterCompletePaymentSearchModel(
    val specialty: String?,
    val vnInsNum: String?,
    val gender: Long?,
    val registerCode: String?,
    val customerName: String?,
    val dateOfBirth: LocalDate? = null,
    val paymentFromDate: String?,
    val paymentToDate: String?,
    val registerType: Long?,
    val customerType: String?,
    val feeEmp: Long?,
    val medicalStatus: String?,
    val treatmentDirection: String?,
) {
}