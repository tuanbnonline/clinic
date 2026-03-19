package vn.vietlife.outpatientservice.business.examination.dto.response

import java.time.LocalDate
import java.util.UUID
data class ExportNursingCareResponseDTO(

    var index: Int? = 0,
    val registerId: UUID? = null,
    val registerCode: String? = null,

    val examId: UUID? = null,
    val examCode: String? = null,

    val patientId: UUID? = null,
    val patientName: String? = null,

    val genderName: String? = null,
    val dateOfBirth: LocalDate? = null,
    val dateOfBirthString: String? = null,
    val phoneNumber: String? = null,

    val targetName: String? = null,
    val serviceName: String? = null,

    val icd: String? = null,

    val doctorId: UUID? = null,
    val doctorName: String? = null,

    val nursingLevel: String? = null,

    val examDate: LocalDate? = null,
    val examDateString: String? = null,

    val note: String? = null,

    val nursingStatus: String? = null
)