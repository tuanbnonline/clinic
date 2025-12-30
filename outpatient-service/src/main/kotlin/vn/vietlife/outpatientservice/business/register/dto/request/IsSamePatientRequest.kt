package vn.vietlife.outpatientservice.business.register.dto.request

import java.time.LocalDate
import java.util.*

data class IsSamePatientRequest(
    val fullName: String? = null,
    val gender: UUID? = null,
    val phoneNumber: String? = null,
    val dateOfBirth: LocalDate? = null,
    val fullAddress: String? = null,
)
