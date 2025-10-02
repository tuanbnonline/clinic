package vn.vietlife.reportservice.form.payload.projection.examination

import java.time.LocalDateTime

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
    val orderAt: LocalDateTime
    val orderDoctor: String
}

interface RegisterOrderServicesProjection {
    val serviceGroupId: String
    val serviceGroupName: String
    val serviceName: String
    val quantity: String
    val serviceDepartment: String
}