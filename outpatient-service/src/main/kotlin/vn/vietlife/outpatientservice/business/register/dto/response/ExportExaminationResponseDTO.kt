package vn.vietlife.outpatientservice.business.register.dto.response

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

data class ExportExaminationResponseDTO(

    var index: Int = 0,
    val registerId: UUID? = null,
    val registerCode: String? = null,
    val examNumber: String? = null,

    val patientId: UUID? = null,
    val pid: String? = null,
    val fullName: String? = null,

    val genderId: UUID? = null,
    val genderName: String? = null,

    val phoneNumber: String? = null,
    val address: String? = null,

    val dateOfBirth: LocalDate? = null,

    val dateOfBirthString: String? = null,

    val age: Int? = null,
    val citizenId: String? = null,

    val priority: Boolean? = null,
    val priorityId: UUID? = null,
    val priorityName: String? = null,

    val diagnosis: String? = null,
    val treatmentPlan: String? = null,

    val examinationStatus: String? = null,

    val serviceId: UUID? = null,
    val serviceName: String? = null,

    val doctorId: UUID? = null,
    val doctorName: String? = null,

    val createdAt: LocalDateTime? = null,
    val createdAtString: String? = null,

    val registerType: UUID? = null,
    val registerTypeName: String? = null,

    val priceType: UUID? = null,

    val examId: UUID? = null,

    val isAppointment: Boolean? = null,

    val resourceVisitId: UUID? = null,
    val resourceVisitName: String? = null,

    val resourceUserId: UUID? = null,
    val resourceUserName: String? = null,

    val feeStatus: String? = null,
    val serviceStatus: String? = null

)