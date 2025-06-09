package vn.vietlife.outpatientservice.business.register.dto.response

import java.time.LocalDate
import java.time.LocalDateTime

interface IExamPatient {
    val examId: Long?
    val examNumber: String?
    val patientId: Long?
    val serviceId: Long?
    val deptId: Long?
    val doctorId: Long?
    val protocolId: Long?
    val examDocType: Int?
    val examDate: LocalDate?
    val examTime: LocalDateTime?
    val examStatus: Int?
    val finishedAt: LocalDateTime?

    val patientName: String?
    val patientAddress: String?
    val patientGender: Long?
    val patientGenderName: String?
    val patientAge: Long?
    val patientBirth: LocalDate?
}