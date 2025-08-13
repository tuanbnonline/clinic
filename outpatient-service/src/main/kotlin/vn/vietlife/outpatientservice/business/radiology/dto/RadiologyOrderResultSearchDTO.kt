package vn.vietlife.outpatientservice.business.radiology.dto

import java.time.LocalDateTime

class RadiologyOrderResultSearch {
    var registerCode: String? = null
    var registerOrderNumber: String? = null
    var patientName: String? = null
    var deptOrder: Long? = null
    var fromOrderAt: LocalDateTime? = null
    var toOrderAt: LocalDateTime? = null
    var userOrder: Long? = null
}


interface RadiologyOrderResultSearchResponse {
    var registerOrderNumber: String?
    var serviceId: Long?
    var serviceCode: String?
    var serviceName: String?
    var orderAt: LocalDateTime?
}
