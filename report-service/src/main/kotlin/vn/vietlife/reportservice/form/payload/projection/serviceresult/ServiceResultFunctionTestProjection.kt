package vn.vietlife.reportservice.form.payload.projection.serviceresult

interface ServiceResultFunctionTestProjection {
    val logo: String?
    val siteName: String?
    val siteAddress: String?
    val sitePhone: String?
    val siteWebsite: String?
    val siteEmail: String?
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