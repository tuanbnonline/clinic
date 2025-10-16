package vn.vietlife.reportservice.paraclinical.dto.serviceresult

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

interface ServiceResultRadiologyProjection {
    var serviceResultRadiologyId: UUID?
    var pid: String?
    var registerCode: String?
    var patientName: String?
    var age: String?
    var dateOfBirth: LocalDate?
    var patientGender: String?
    var patientAddress: String?
    var orderDoctor: String?
    var orderTime: LocalDateTime?
    var serviceName: String?
    var description: String?
    var diagnosis: String?
    var conclusion: String?
    var signedAt: LocalDateTime?
    var signedBy: String?
}