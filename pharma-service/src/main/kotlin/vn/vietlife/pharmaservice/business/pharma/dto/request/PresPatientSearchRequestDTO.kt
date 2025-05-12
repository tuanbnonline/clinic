package vn.vietlife.pharmaservice.business.pharma.dto.request

import java.time.LocalDate

data class PresPatientSearchRequestDTO(
    var pid: String? = null,
    var fullName: String? = null,
    var dateOfBirth: LocalDate? = null,
    var phoneNumber: String? = null,
    var gender: Long? = null,
    var idNum: String? = null,
)
