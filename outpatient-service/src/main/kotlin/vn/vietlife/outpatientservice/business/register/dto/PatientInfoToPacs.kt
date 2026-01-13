package vn.vietlife.outpatientservice.business.register.dto

import java.util.*

data class PatientInfoToPacs(
    var patientId: UUID,
    var patientCode: String,
    var idNum: String,
    var patientName: String,
    var gender: String,
    var patientPhoneNumber: String,
    var dateOfBirth: String,
    var fullAddress: String,
) {
}