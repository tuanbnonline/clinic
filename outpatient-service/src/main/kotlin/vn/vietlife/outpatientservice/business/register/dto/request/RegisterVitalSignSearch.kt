package vn.vietlife.outpatientservice.business.register.dto.request

import java.time.LocalDate

class RegisterVitalSignSearch(
    var patientName: String?,
    var registerNumber: String?,
    val pid: String?,
    val birthDate: LocalDate?,
    val gender: Long?,
    val phoneNumber: String?,
    val receptionist: Long?,
    val requestType: Long?,
    val requestGroupType: Long?,
) {

}