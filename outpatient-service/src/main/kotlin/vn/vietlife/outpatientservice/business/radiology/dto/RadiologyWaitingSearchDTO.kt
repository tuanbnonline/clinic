package vn.vietlife.outpatientservice.business.radiology.dto

import java.time.LocalDate
import java.time.LocalDateTime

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
    var serviceGroupId: Long? = null
}

interface RadiologyWaitingSearchResponse {
    var serviceResultId: Long?
    var registerCode: String?
    var registerOrderNumber: String?
    var patientName: String?
    var gender: String?
    var dateOfBirth: LocalDate?

    var deptOrder: Long?
    var deptOrderName: String?
    var orderAt: LocalDateTime?

    var serviceGroupId: Long?
    var serviceGroupCode: String?
    var serviceGroupName: String?
    var serviceGroupTypeCode: String?
    var serviceId: Long?
    var serviceCode: String?
    var serviceName: String?

    var requestType: Long?
    var requestTypeName: String?

    var deptService: Long?
    var deptServiceName: String?
}
