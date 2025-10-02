package vn.vietlife.reportservice.form.payload.projection.examination

import java.time.LocalDateTime

interface ExamPrescriptionProjection {
    val prescriptionCode: String
    val pid: String
    val registerCode: String
    val patientFullName: String
    val patientGender: String
    val patientAge: String
    val patientAddress: String
    val diagnosis: String
    val note: String
    val orderAt: LocalDateTime
    val orderDoctor: String
}

interface ExamPrescriptionDetailProjection {
    val pharmaName: String
    val unitName: String
    val quantity: String
    val guide: String
}