package vn.vietlife.outpatientservice.business.register.dto.response.registerservice

interface RegisterServiceStatistics {
    val departmentName: String?
    val departmentId: Long?
    val registerServiceWaiting: Long?
    val totalRegisterService: Long?
}