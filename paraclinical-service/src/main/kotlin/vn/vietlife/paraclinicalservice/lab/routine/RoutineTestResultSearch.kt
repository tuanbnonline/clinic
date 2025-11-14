package vn.vietlife.paraclinicalservice.lab.routine

import java.time.LocalDate
import java.util.UUID

class RoutineTestResultSearch(
    var sid: String? = null,
//    var registerCode: String? = null,
//    var patientCode: String? = null,
    var serviceGroupCode: List<String>? = listOf(),
    var patientName: String? = null,
    var fromCollectedDate: LocalDate? = null,
    var toCollectedDate: LocalDate? = null,
    var resultHeaderStatuses: Array<String>? = emptyArray(),
    var isOutService: Boolean = false,
//    var fromDateOrder: LocalDate? = null,
//    var toDateOrder: LocalDate? = null,
//    var serviceGroupId: UUID? = null,
//    var deptOrder: Long? = null,
//    var userOrder: LocalDate? = null,
//    var requestType: Long? = null,
)

interface TestResultSearchResponse {
    var resultHeaderId: UUID?
    val resultHeaderCode: String?
    var sid: String?
    var pid: String?
    var patientName: String?
    var serviceGroupId: UUID?
    var serviceGroupCode: String?
    val registerOrderNumber: String?
}