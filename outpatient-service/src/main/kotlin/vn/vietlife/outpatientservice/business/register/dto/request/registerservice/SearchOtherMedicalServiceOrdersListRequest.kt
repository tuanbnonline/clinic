package vn.vietlife.outpatientservice.business.register.dto.request.registerservice

import vn.vietlife.core.constant.ServiceType
import vn.vietlife.core.constant.payment.FeeStatus
import java.time.LocalDate
import java.util.*

data class SearchOtherMedicalServiceOrdersListRequest(
    var serviceTypeCodes: List<String> = ServiceType.entries.map { it.code },
    var patientCode: String? = null,
    var registerCode: String? = null,
    var patientFullName: String? = null,
    var serviceId: UUID? = null,
    var userOrderName: String? = null,
    var feeStatus: FeeStatus? = null,
    var fromRegisterServiceCreatedAt: LocalDate? = null,
    var toRegisterServiceCreatedAt: LocalDate? = null,
) {
    fun normalize(): SearchOtherMedicalServiceOrdersListRequest = apply {
        if (patientCode?.isBlank() == true) patientCode = null
        if (registerCode?.isBlank() == true) registerCode = null
        if (patientFullName?.isBlank() == true) patientFullName = null
        if (userOrderName?.isBlank() == true) userOrderName = null
        if (
            fromRegisterServiceCreatedAt != null &&
            toRegisterServiceCreatedAt != null &&
            fromRegisterServiceCreatedAt == toRegisterServiceCreatedAt
        ) {
            toRegisterServiceCreatedAt = toRegisterServiceCreatedAt!!.plusDays(1)
        } else if (fromRegisterServiceCreatedAt == null && toRegisterServiceCreatedAt != null) {
            toRegisterServiceCreatedAt = toRegisterServiceCreatedAt!!.plusDays(1)
        } else if (fromRegisterServiceCreatedAt != null && toRegisterServiceCreatedAt == null) {
            fromRegisterServiceCreatedAt = fromRegisterServiceCreatedAt!!.plusDays(-1)
        }
    }
}
