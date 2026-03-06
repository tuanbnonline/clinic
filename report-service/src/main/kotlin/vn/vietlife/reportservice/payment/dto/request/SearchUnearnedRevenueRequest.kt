package vn.vietlife.reportservice.payment.dto.request

import java.time.LocalDate
import java.util.UUID

data class SearchUnearnedRevenueRequest(
    var siteId: UUID? = null,
    var fromDate: LocalDate? = null,
    var toDate: LocalDate? = null,
    var registerCode: String? = null,
    var patientName: String? = null,
    var serviceGroupName: String? = null,
    var serviceName: String? = null,

) {
    fun normalize(): SearchUnearnedRevenueRequest = apply {
        if (patientName?.isBlank() == true) patientName = null
        if (registerCode?.isBlank() == true) registerCode = null
        if (serviceGroupName?.isBlank() == true) serviceGroupName = null
        if (serviceName?.isBlank() == true) serviceName = null
    }

}