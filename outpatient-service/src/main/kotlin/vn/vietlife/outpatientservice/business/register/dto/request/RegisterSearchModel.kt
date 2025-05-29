package vn.vietlife.outpatientservice.business.register.dto.request

import java.time.LocalDate

data class RegisterSearchModel(
    var fullName: String? = null,
    var registerCode: String? = null,
    var patientCode: String? = null,
    var registerDateFromDate: LocalDate? = null,
    var registerDateToDate: LocalDate? = null,
    var statusId: Long? = null,
) {
}