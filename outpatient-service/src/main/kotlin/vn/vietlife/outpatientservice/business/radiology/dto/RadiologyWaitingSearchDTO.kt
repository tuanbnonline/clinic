package vn.vietlife.outpatientservice.business.radiology.dto

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

class RadiologyWaitingSearch {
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

interface RadiologyWaitingSearchResponse {
    var serviceResultId: UUID?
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
