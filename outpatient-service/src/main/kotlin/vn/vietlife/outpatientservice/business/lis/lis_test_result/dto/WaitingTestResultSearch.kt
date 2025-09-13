package vn.vietlife.outpatientservice.business.lis.lis_test_result.dto

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

data class WaitingTestSearch(
    var sid: String? = null,
    var registerCode: String? = null,
    var pid: String? = null,
    var patientName: String? = null,
    var fromDateOrder: LocalDate? = null,
    var toDateOrder: LocalDate? = null,
    var serviceGroupId: UUID? = null,
    var scope: String? = null,
    var deptOrders: List<UUID>? = listOf(),
    var deptServices: List<UUID>? = listOf(),
    var requestType: UUID? = null,
    var siteId: UUID? = null,// default current site
)

interface WaitingTestSearchResponse {
    val sid: String?
    val registerCode: String?
    val patientName: String?
    val registerOrderNumber: String?
    val outService: Boolean?
    var scope: String?
    val orderAt: LocalDateTime?
    val deptOrder: UUID?
    val deptOrderName: String?
    val userOrder: UUID?
    val userOrderName: String?
    val deptService: UUID?
    val deptServiceName: String?
    val serviceGroupName: String?
    val collectedAt: LocalDateTime?
}