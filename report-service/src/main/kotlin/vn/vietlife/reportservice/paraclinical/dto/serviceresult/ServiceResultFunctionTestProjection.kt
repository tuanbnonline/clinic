package vn.vietlife.reportservice.paraclinical.dto.serviceresult

import java.time.LocalDate
import java.time.LocalDateTime

interface ServiceResultFunctionTestProjection {
    val registerOrderNumber: String?
    val pid: String?
    val registerCode: String?
    val patientName: String?
    val patientGender: String?
    val dateOfBirth: LocalDate?
    val patientAddress: String?
    val orderDoctor: String?
    val diagnosis: String?
    val note: String?
    val orderTime: LocalDateTime?
    val description: String?
    val conclusion: String?
    val serviceName: String?
    val signedAt: LocalDateTime?
    val signedBy: String?
}