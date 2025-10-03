package vn.vietlife.reportservice.form.payload.projection.serviceresult

interface ServiceResultRadiologyProjection {
    val registerOrderNumber: String?
    val pid: String?
    val registerCode: String?
    val patientFullName: String?
    val patientGender: String?
    val patientAge: String?
    val patientAddress: String?
    val orderDoctor: String?
    val diagnosis: String?
    val note: String?
    val orderAt: String?
    val doctorName: String?
    val orderTime: String?
    val description: String?
    val conclusion: String?
    val service: String?
    val signedAt: String?
}