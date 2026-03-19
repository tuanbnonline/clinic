package vn.vietlife.outpatientservice.business.register.dto.response

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

data class ExportVitalSignResponseDTO(

    var index: Int? = 0,
    val registerId: UUID? = null,
    val registerCode: String? = null,
    val registerDate: LocalDateTime? = null,
    val registerNumber: String? = null,
    val registerDateString: String? = null,
    val requestType: UUID? = null,
    val requestTypeName: String? = null,
    val receptionistId: UUID? = null,
    val receptionistName: String? = null,

    val patientId: UUID? = null,
    val patientCode: String? = null,
    val patientName: String? = null,

    val gender: UUID? = null,
    val genderName: String? = null,

    val dateOfBirth: LocalDate? = null,
    val dateOfBirthString: String? = null,
    val address: String? = null,
    val phoneNumber: String? = null,
    val createdDate: LocalDate? = null,
    val createdDateString: String? = null,
)