package vn.vietlife.outpatientservice.business.register.dto.response

import vn.vietlife.outpatientservice.business.examination.entity.ExamEntity
import vn.vietlife.outpatientservice.business.register.constants.ExaminationDocType
import vn.vietlife.outpatientservice.business.register.constants.ExaminationStatus
import vn.vietlife.outpatientservice.business.register.entity.PatientEntity
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

data class ExamPatientDTO(
    val examId: UUID?,
    val examNumber: String?,
    val patientId: UUID?,
    val serviceId: UUID?,
    val deptId: UUID?,
    val doctorId: UUID?,
    val examDocType: ExaminationDocType?,
    val examDate: LocalDate?,
    val examTime: LocalDateTime?,
    val examStatus: ExaminationStatus?,
    val finishedAt: LocalDateTime?,

    val patientName: String?,
    val patientAddress: String?,
    val patientGender: UUID?,
    val patientGenderName: String?,
    val patientAge: Int?,
    val patientBirth: LocalDate?,
) {
    constructor(exam: ExamEntity, patient: PatientEntity, genderName: String) : this(
        examId = exam.id,
        examNumber = exam.examNumber,
        patientId = exam.patientId,
        serviceId = exam.serviceId,
        deptId = exam.deptId,
        doctorId = exam.doctorId,
        examDocType = exam.examDocType,
        examDate = exam.examDate,
        examTime = exam.examTime,
        examStatus = exam.examStatus,
        finishedAt = exam.finishedAt,
        patientName = patient.fullName,
        patientAddress = patient.fullAddress,
        patientGender = patient.gender,
        patientGenderName = genderName,
        patientAge = patient.yearOfBirth,
        patientBirth = patient.dateOfBirth,
    )
}