package vn.vietlife.outpatientservice.business.radiology.dto

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

class RadiologyCompleteSearch {
    var registerCode: String? = null
    var registerOrderNumber: String? = null
    var patientName: String? = null
    var fromDateOfBirth: LocalDateTime? = null
    var toDateOfBirth: LocalDateTime? = null
    var deptOrder: Long? = null
    var fromOrderAt: LocalDateTime? = null
    var toOrderAt: LocalDateTime? = null
    var requestType: Long? = null //Loai tham kham
    var deptService: Long? = null
    var serviceGroupId: UUID? = null
}


class RadiologyCompleteSearchResponse {
    var serviceResultId: UUID? = null
    var resultHeaderId: UUID? = null
    var registerCode: String? = null
    var registerOrderNumber: String? = null
    var patientName: String? = null
    var gender: String? = null
    var dateOfBirth: LocalDate? = null

    var deptOrder: Long? = null
    var deptOrderName: String? = null
    var orderAt: LocalDateTime? = null

    var serviceGroupId: UUID? = null
    var serviceGroupCode: String? = null
    var serviceGroupName: String? = null
    var serviceGroupTypeCode: String? = null
    var serviceId: UUID? = null
    var serviceCode: String? = null
    var serviceName: String? = null

    var requestType: Long? = null
    var requestTypeName: String? = null

    var deptService: Long? = null
    var deptServiceName: String? = null

    var fileUrls: List<String>? = listOf()
}


interface RadiologyCompleteSearchProj {
    var serviceResultId: UUID?
    var resultHeaderId: UUID?
    var registerCode: String?
    var registerOrderNumber: String?
    var patientName: String?
    var gender: String?
    var dateOfBirth: LocalDate?

    var deptOrder: Long?
    var deptOrderName: String?
    var orderAt: LocalDateTime?

    var serviceGroupId: UUID?
    var serviceGroupCode: String?
    var serviceGroupName: String?
    var serviceGroupTypeCode: String?
    var serviceId: UUID?
    var serviceCode: String?
    var serviceName: String?

    var requestType: Long?
    var requestTypeName: String?

    var deptService: Long?
    var deptServiceName: String?
}