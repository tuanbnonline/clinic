package vn.vietlife.outpatientservice.business.lis.lis_test_result.dto

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

data class WaitingTestSearch(
    var sid: String? = null,
    var registerCode: String? = null,
    var pid: String? = null,
    var patientName: String? = null,
    var fromDateOfBirth: LocalDate? = null,
    var toDateOfBirth: LocalDate? = null,
    var fromDateOrder: LocalDate? = null,
    var toDateOrder: LocalDate? = null,
    var serviceGroupId: UUID? = null,
    var deptOrder: UUID? = null,
//    var userOrder: LocalDate? = null,
    var requestType: UUID? = null,
)

interface WaitingTestSearchResponse {
    val sid: String?
    val registerCode: String?
    val patientName: String?
    val orderAt: LocalDateTime?
    val deptOrder: UUID?
    val deptName: String?
    val orderBy: UUID?
    val orderName: String?
    val serviceGroupName: String?
    val collectedAt: LocalDateTime?
}