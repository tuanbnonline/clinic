package vn.vietlife.reportservice.form.payload.projection.examination

import java.time.LocalDateTime

interface ReferralHospitalizationProjection {
    val patientFullName: String
    val patientBirthDate: String
    val patientGender: String
    val patientAddress: String
    val diagnosis: String
    val hospitalName: String
    val examAt: LocalDateTime
    val examDoctor: String
}