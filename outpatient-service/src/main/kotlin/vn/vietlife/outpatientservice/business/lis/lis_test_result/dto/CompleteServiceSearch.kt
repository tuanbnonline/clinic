package vn.vietlife.outpatientservice.business.lis.lis_test_result.dto

import java.time.LocalDate
import java.time.LocalDateTime

class CompleteServiceSearch(
    var pid: String? = null,
    var sid: String? = null,
    var patientName: String? = null,
    var registerOrderNumber: String? = null,
    var fromDateOfBirth: LocalDate? = null,
    var toDateOfBirth: LocalDate? = null,
    var serviceGroupCode: String? = null,
    var visitType: Long? = null,//Loai Tham Kham
    var fromOrderAt: LocalDate? = null,
    var toOrderAt: LocalDate? = null,
    var deptOrder: String? = null,
)


interface CompleteServiceSearchResponse {
    var pid: String?
    var sid: String?
    var registerCode: String?
    var registerOrderNumber: String?
    var patientName: String?
    var gender: String?
    var yearOfBirth: Int?
    var deptBy: Long?
    var deptName: String?
    var orderBy: Long?
    var orderName: String?
    var orderAt: LocalDateTime?
    var serviceId: Long?
    var serviceCode: String?
    var serviceName: String?
    var collectedBy: Long?
    var collectedName: String?
    var collectedAt: LocalDateTime?
    var signedBy: Long?
    var signedName: String?
}
