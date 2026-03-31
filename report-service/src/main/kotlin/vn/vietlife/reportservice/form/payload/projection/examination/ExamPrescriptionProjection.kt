package vn.vietlife.reportservice.form.payload.projection.examination

import java.time.LocalDate
import java.time.LocalDateTime

interface ExamPrescriptionProjection {
    val prescriptionCode: String
    val pid: String
    val registerCode: String
    val patientFullName: String
    val patientGender: String
    val patientAge: String
    val patientBirthDate: LocalDate
    val patientWeight: String
    val patientAddress: String
    val diagnosis: String
    val icds: String
    val note: String
    val fromDate: LocalDate
    val toDate: LocalDate
    val orderAt: LocalDateTime
    val orderDoctor: String
    val examDate: LocalDate
    val patientDateOfBirth: LocalDate
    val icdCode: String
    val icdContent: String
    val appointmentDate: LocalDate
    val icdsIsPrimary: String
}

interface ExamPrescriptionDetailProjection {
    val pharmaName: String
    val unitName: String
    val quantity: String
    val guide: String
    val pharmaClassCode: String
}