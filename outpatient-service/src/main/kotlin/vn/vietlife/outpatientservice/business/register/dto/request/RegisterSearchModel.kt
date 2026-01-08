package vn.vietlife.outpatientservice.business.register.dto.request

import java.time.LocalDate
import java.util.*

data class RegisterSearchModel(
    var fullName: String? = null,
    var registerCode: String? = null,
    var patientCode: String? = null,
    var patientId: UUID? = null,
    var fromDateOfBirth: LocalDate? = null,
    var toDateOfBirth: LocalDate? = null,
    var gender: UUID? = null,
    var phoneNumber: String? = null,
    var createdBy: UUID? = null,
    var registerEmpId: UUID? = null,
    var requestType: UUID? = null,
    var registerDateFromDate: LocalDate? = null,
    var registerDateToDate: LocalDate? = null,
    var visitType: List<UUID>? = null,
) {
    fun isVisitTypeNull(): Boolean {
        return visitType == null
    }
}