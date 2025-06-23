package vn.vietlife.outpatientservice.business.register.dto.request

import java.time.LocalDate

class RegisterVitalSignSearch(
    var patientName: String?,
    var registerNumber: String?,
    var pid: String?,
    val birthDate: LocalDate?,
    val gender: Long?,
    var phoneNumber: String?,
    val receptionist: Long?,
    val requestType: Long?,
) {

}