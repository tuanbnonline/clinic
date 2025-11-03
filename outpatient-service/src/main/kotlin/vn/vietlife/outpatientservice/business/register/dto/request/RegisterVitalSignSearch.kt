package vn.vietlife.outpatientservice.business.register.dto.request

import java.time.LocalDate
import java.util.*

class RegisterVitalSignSearch(
    var patientName: String?,
    var registerNumber: String?,
    var pid: String?,
    val birthDate: LocalDate?,
    val gender: UUID?,
    var phoneNumber: String?,
    val receptionist: UUID?,
    val requestType: UUID?,
    var registerDateFrom: LocalDate?,
    var registerDateTo: LocalDate?,
)