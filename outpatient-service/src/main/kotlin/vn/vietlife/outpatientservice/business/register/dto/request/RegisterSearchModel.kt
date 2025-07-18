package vn.vietlife.outpatientservice.business.register.dto.request

import java.time.LocalDate

data class RegisterSearchModel(
    var fullName: String? = null,
    var registerCode: String? = null,
    var patientCode: String? = null,
    var fromDateOfBirth: LocalDate? = null,
    var toDateOfBirth: LocalDate? = null,
    var gender: Long? = null,
    var phoneNumber: String? = null,
    var createdBy: Long? = null,
    var requestType: Long? = null,
    var registerDateFromDate: LocalDate? = null,
    var registerDateToDate: LocalDate? = null,
    var statusId: Long? = null,
) {
}