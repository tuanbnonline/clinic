package vn.vietlife.outpatientservice.business.register.dto.response.registerservice

import java.time.LocalDate
import java.time.LocalDateTime

interface RegisterServiceCoordination {
    val registerServiceId: Long?
    val registerCode: String?
    val registerOrderNumber: String?
    val customerName: String?
    val gender: Long?
    val age: Long?
    val serviceName: String?
    val registerDate: LocalDateTime?
    val departmentId: Long?

}