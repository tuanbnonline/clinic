package vn.vietlife.reportservice.form.payload.projection.examination

import java.time.LocalDate
import java.time.LocalDateTime

interface ExaminationResultProjection {
    val pid: String
    val registerCode: String
    val patientFullName: String
    val patientBirthDate: LocalDate
    val patientGender: String
    val patientAddress: String
    val serviceName: String
    val doctorName: String
//    val examReasons: String
    val icdCode: String
    val icdContent: String
    val treatmentConclusion: String
    val treatmentConsultation: String
    var treatmentPlan: String
    val appointmentDate: LocalDate
    val examFinishedAt: LocalDateTime
}