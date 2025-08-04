package vn.vietlife.outpatientservice.business.radiology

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
    var registerCode: String?
    var registerOrderNumber: String?
    var patientName: String?
    var gender: String?
    var dateOfBirth: LocalDateTime?

    var deptOrder: Long?
    var deptOrderName: String?
    var orderAt: LocalDateTime?

    var serviceGroupId: Long?
    var serviceGroupCode: String?
    var serviceGroupName: String?

    var serviceId: Long?
    var serviceCode: String?
    var serviceName: String?

    var requestTypeId: Long?
    var requestTypeName: String?

    var deptServiceId: Long?
    var deptServiceName: String?
}
