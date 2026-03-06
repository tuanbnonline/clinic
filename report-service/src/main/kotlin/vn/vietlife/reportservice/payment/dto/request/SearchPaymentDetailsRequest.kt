package vn.vietlife.reportservice.payment.dto.request

import java.time.LocalDate
import java.util.UUID

data class SearchPaymentDetailsRequest(
    var siteId: UUID? = null,
    var fromDate: LocalDate? = null,
    var toDate: LocalDate? = null,
    var code: String? = null,
    var patientName: String? = null,

) {
    fun normalize(): SearchPaymentDetailsRequest = apply {
        if (code?.isBlank() == true) code = null
        if (patientName?.isBlank() == true) patientName = null
    }

}