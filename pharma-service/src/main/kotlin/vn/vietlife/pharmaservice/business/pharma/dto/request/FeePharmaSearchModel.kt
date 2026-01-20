package vn.vietlife.pharmaservice.business.pharma.dto.request

import java.time.LocalDate

data class FeePharmaSearchModel(
    val feeNumber: String? = null,
    val registerCode: String? = null,
    val fromDate: LocalDate? = null,
    val toDate: LocalDate? = null,
    val patientName: String? = null,
    val patientPhoneNumber: String? = null,
    val patientAddress: String? = null,
) {
}