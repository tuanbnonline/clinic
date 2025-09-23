package vn.vietlife.paraclinicalservice.business.dto.response

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

interface ServiceResultFunctionalTestResponse {
    val registerServiceId: UUID?
    val serviceResultHeaderId: UUID?
    val serviceResultFunctionTestId: UUID?
    val registerOrderNumber: String?
    val registerCode: String?
    val patientName: String?
    val gender: String?
    val dateOfBirth: LocalDate?
    val groupService: String?
    val serviceName: String?
    val signedAt: LocalDateTime?
    val signedBy: String?
}