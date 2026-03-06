package vn.vietlife.reportservice.payment.dto.request

import java.time.LocalDate
import java.util.UUID

data class SearchServiceRevenueDetailsRequest(
    var siteId: UUID? = null,
    var fromDate: LocalDate? = null,
    var toDate: LocalDate? = null,
    var registerCode: String? = null,
    var patientName: String? = null,
    var serviceGroupName: String? = null,
    var serviceName: String? = null,
    var resourceVisit: String? = null,
    var userOrder: String? = null,
    var userAdditional: String? = null,
    var userService: String? = null,

) {
    fun normalize(): SearchServiceRevenueDetailsRequest = apply {
        if (patientName?.isBlank() == true) patientName = null
        if (registerCode?.isBlank() == true) registerCode = null
        if (serviceGroupName?.isBlank() == true) serviceGroupName = null
        if (serviceName?.isBlank() == true) serviceName = null
        if (resourceVisit?.isBlank() == true) resourceVisit = null
        if (userOrder?.isBlank() == true) userOrder = null
        if (userAdditional?.isBlank() == true) userAdditional = null
        if (userService?.isBlank() == true) userService = null
    }

}