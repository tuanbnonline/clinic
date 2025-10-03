package vn.vietlife.reportservice.paraclinical.dto.serviceresult

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

interface ServiceResultRadiologyProjection {
    var serviceResultRadiologyId: UUID?
    var customerCode: String?
    var registerCode: String?
    var customerName: String?
    var age: String?
    var dateOfBirth: LocalDate?
    var gender: String?
    var fullAddress: String?
    var userOrder: String?
    var orderAt: LocalDateTime?
    var serviceName: String?
    var description: String?
    var conclusion: String?
}