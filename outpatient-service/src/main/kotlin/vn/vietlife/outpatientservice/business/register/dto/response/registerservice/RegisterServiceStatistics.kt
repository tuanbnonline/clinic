package vn.vietlife.outpatientservice.business.register.dto.response.registerservice

import java.util.*

interface RegisterServiceStatistics {
    val departmentName: String?
    val departmentId: UUID?
    val registerServiceWaiting: Long?
    val totalRegisterService: Long?
}