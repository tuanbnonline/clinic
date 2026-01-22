package vn.vietlife.paraclinicalservice.lab.history

import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import java.time.LocalDateTime
import java.util.*

class TestResultHistorySearch(
    var pid: String? = null,
    var sid: String? = null,
    var registerCode: String? = null,
    var registerOrderNumber: String? = null,
    var patientName: String? = null,
    var orderName: String? = null,
    var serviceGroupCodes: MutableList<String>? = mutableListOf(),
    var resultHeaderStatuses: Array<String>? = emptyArray()
)


interface TestResultHistorySearchResponse {
    var resultHeaderId: UUID?
    var pid: String?
    var sid: String?
    var registerCode: String?
    var registerOrderNumber: String?
    var patientName: String?
    var gender: String?
    var yearOfBirth: Int?
    var deptBy: UUID?
    var deptName: String?
    var orderBy: UUID?
    var orderName: String?
    var orderAt: LocalDateTime?
    var collectedBy: UUID?
    var collectedName: String?
    var collectedAt: LocalDateTime?
    var resultHeaderStatus: ClsServiceResultHeaderStatus?
    var signedAt: LocalDateTime?
    var signedBy: UUID?
    var signedName: String?
    var outService: Boolean?


}
data class TestResultHistorySearchRegister(
    var registerId: UUID,
    var searchKeyword: String? = null,
)