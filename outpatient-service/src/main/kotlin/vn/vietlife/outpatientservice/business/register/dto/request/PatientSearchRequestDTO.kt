package vn.vietlife.outpatientservice.business.register.dto.request

import java.time.LocalDate
import java.util.*

data class PatientSearchRequestDTO(
    var pid: String? = null,
    var fullName: String? = null,
    var dateOfBirth: LocalDate? = null,
    var phoneNumber: String? = null,
    var gender: UUID? = null,
    var idNum: String? = null,
    var fullAddress: String? = null,
    var site: UUID? = null,
    var createdFrom: LocalDate? = null,
    var createdTo: LocalDate? = null,
    var dateOfBirthFrom: LocalDate? = null,
    var dateOfBirthTo: LocalDate? = null,
    var duplicateCustomerItems: List<String>? = listOf(),
)
