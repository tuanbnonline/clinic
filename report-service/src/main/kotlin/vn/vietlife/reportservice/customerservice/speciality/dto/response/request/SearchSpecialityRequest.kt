package vn.vietlife.reportservice.customerservice.speciality.dto.response.request

import java.time.LocalDate
import java.util.UUID

data class SearchSpecialityRequest(
    var feeNumber: String? = null,
    var customerName: String? = null,
    var patientPhoneNumber: String? = null,
    var site: UUID? = null,
    var department: UUID? = null,
    var resource: UUID? = null,
    var doctorEmployee: UUID? = null,
    var isAppointment: Boolean? = null,
    var fromDate: LocalDate? = null,
    var toDate: LocalDate? = null,
) {

    fun normalize(): SearchSpecialityRequest = apply {
        feeNumber = feeNumber?.takeIf { it.isNotBlank() }
        customerName = customerName?.takeIf { it.isNotBlank() }
        patientPhoneNumber = patientPhoneNumber?.takeIf { it.isNotBlank() }
        isAppointment = if (isAppointment == false) null else isAppointment
    }
}