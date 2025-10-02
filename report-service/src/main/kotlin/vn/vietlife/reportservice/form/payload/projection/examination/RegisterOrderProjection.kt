package vn.vietlife.reportservice.form.payload.projection.examination

interface RegisterOrderProjection {
    val siteName: String
    val siteAddress: String
    val sitePhone: String
    val siteWebsite: String
    val siteEmail: String
    val registerOrderNumber: String
    val pid: String
    val registerCode: String
    val patientFullName: String
    val patientGender: String
    val patientAge: String
    val patientAddress: String
    val orderDepartment: String
    val diagnosis: String
    val note: String
    val orderAt: String
    val orderDoctor: String
}

interface RegisterOrderServicesProjection {
    val serviceGroupName: String
    val serviceName: String
    val quantity: String
    val serviceDepartment: String
}