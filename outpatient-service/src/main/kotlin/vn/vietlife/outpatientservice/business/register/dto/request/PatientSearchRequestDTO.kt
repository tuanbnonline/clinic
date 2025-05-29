package vn.vietlife.outpatientservice.business.register.dto.request

import java.time.LocalDate

data class PatientSearchRequestDTO(
    var pid: String? = null,
    var fullName: String? = null,
    var dateOfBirth: LocalDate? = null,
    var phoneNumber: String? = null,
    var gender: Long? = null,
    var idNum: String? = null,
    var fullAddress: String? = null,
    var site: Long? = null,
    var createdFrom: LocalDate? = null,
    var createdTo: LocalDate? = null,
)
