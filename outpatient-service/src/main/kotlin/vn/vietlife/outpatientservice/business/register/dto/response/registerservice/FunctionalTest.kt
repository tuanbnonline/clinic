package vn.vietlife.outpatientservice.business.register.dto.response.registerservice

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

interface RegisterServiceFunctionalTestResponse {
    val registerServiceId: UUID?
    val registerOrderNumber: String?
    val registerCode: String?
    val patientName: String?
    val gender: Long?
    val dateOfBirth: LocalDate?
    val departmentOrder: String?
    val createdAt: LocalDateTime?
    val groupService: String?

}