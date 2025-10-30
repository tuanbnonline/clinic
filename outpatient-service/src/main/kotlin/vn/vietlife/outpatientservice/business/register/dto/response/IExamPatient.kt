package vn.vietlife.outpatientservice.business.register.dto.response

import vn.vietlife.core.constant.outpatient.ExaminationDocType
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

interface IExamPatient {
    val examId: UUID?
    val examNumber: String?
    val patientId: UUID?
    val serviceId: UUID?
    val serviceName: String?
    val deptId: UUID?
    val deptName: String?
    val doctorId: UUID?
    val doctorName: String?
    val protocolId: UUID?
    val examDocType: ExaminationDocType?
    val examDate: LocalDate?
    val examTime: LocalDateTime?
    val examStatus: Int?
    val finishedAt: LocalDateTime?
    val hasSurvey: Boolean?
}