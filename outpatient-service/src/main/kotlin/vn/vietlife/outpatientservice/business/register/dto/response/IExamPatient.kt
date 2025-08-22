package vn.vietlife.outpatientservice.business.register.dto.response

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

interface IExamPatient {
    val examId: UUID?
    val examNumber: String?
    val patientId: UUID?
    val serviceId: UUID?
    val deptId: UUID?
    val doctorId: UUID?
    val protocolId: UUID?
    val examDocType: Int?
    val examDate: LocalDate?
    val examTime: LocalDateTime?
    val examStatus: Int?
    val finishedAt: LocalDateTime?
    val hasSurvey: Boolean?

    val patientName: String?
    val patientAddress: String?
    val patientGender: UUID?
    val patientGenderName: String?
    val patientAge: Long?
    val patientBirth: LocalDate?
}