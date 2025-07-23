package vn.vietlife.outpatientservice.business.register.dto.labtest

import java.time.LocalDateTime

interface WaitingTestSearchResponse {
    val sid: String?
    val registerCode: String?
    val patientName: String?
    val orderAt: LocalDateTime?
    val deptName: String?
    val orderName: String?
    val serviceGroupName: String?
    val collectedAt: LocalDateTime?
}