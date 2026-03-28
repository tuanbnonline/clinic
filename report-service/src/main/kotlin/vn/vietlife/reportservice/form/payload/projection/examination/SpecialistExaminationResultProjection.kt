package vn.vietlife.reportservice.form.payload.projection.examination

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

interface SpecialistExaminationResultProjection {
    val pid: String
    val registerCode: String
    val patientFullName: String
    val patientBirthDate: LocalDate
    val patientGender: String
    val patientAddress: String
    val serviceName: String
    val doctorName: String
    val examDate: LocalDate
    val relativeFullName: String
    val relativePhoneNumber: String
//    val examReasons: List<String>
//    val examOtherReason: String
//    val pathologicalProcess: String
    val pastMedicalHistory: String
    val presentIllnessHistory: String
    val paraclinicalResults: String
    val compPhysicalExam: String
    val systemicExamination: String
    val icdCode: String
    val icdContent: String
    val treatmentConclusion: String
    val treatmentConsultation: String
    var treatmentPlan: String?
    val appointmentDate: LocalDate
    val examFinishedAt: LocalDateTime
    var patientPhoneNumber: String?
    var examId: UUID
    var icdSummary: String?
    var reasonName: String?
    var pulse: String?
    var bodyTemp: String?
    var bloodPressure: String?
    var respiratoryRate: String?
    var weight: String?
}