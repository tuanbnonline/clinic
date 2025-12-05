package vn.vietlife.reportservice.form.payload.projection.examination

import java.math.BigDecimal
import java.time.LocalDateTime

interface RegisterOrderProjection {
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
    val price: BigDecimal
    val serviceDepartment: String
    val registerOrderNumber: String
}