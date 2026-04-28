package vn.vietlife.paraclinicalservice.lab.complete

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

class CompleteServiceSearch(
    var pid: String? = null,
    var sid: String? = null,
    var patientName: String? = null,
    var registerOrderNumber: String? = null,
    var fromDateOfBirth: LocalDate? = null,
    var toDateOfBirth: LocalDate? = null,
    var serviceGroupCodes: MutableList<String>? = mutableListOf(),
    var requestTypes: List<UUID>? = listOf(),//Loai Tham Kham
    var fromOrderAt: LocalDate? = null,
    var toOrderAt: LocalDate? = null,
    var deptOrders: List<UUID>? = listOf(), //noi chi dinh
)


interface CompleteServiceSearchResponse {
    var resultHeaderId: UUID?
    var pid: String?
    var sid: String?
    var registerCode: String?
    var registerOrderNumber: String?
    var patientName: String?
    var gender: String?
    var yearOfBirth: Int?
    var deptOrder: UUID?
    var deptOrderName: String?
    var deptService: UUID?
    var deptServiceName: String?
    var orderBy: UUID?
    var orderName: String?
    var orderAt: LocalDateTime?
    var serviceId: UUID?
    var serviceCode: String?
    var serviceName: String?
    var serviceGroupCode: String?
    var collectedBy: UUID?
    var collectedName: String?
    var collectedAt: LocalDateTime?
    var signedAt: LocalDateTime?
    var signedBy: UUID?
    var signedName: String?
    var emergency: Boolean?
}
