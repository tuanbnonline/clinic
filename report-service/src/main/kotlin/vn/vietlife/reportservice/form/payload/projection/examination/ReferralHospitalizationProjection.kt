package vn.vietlife.reportservice.form.payload.projection.examination

import java.time.LocalDateTime

interface ReferralHospitalizationProjection {
    var patientFullName: String
    var patientAge: String
    var patientGender: String
    var patientAddress: String
    var diagnosis: String
    var hospitalName: String
    var examAt: LocalDateTime
    var examDoctor: String
}