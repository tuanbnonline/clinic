package vn.vietlife.outpatientservice.business.radiology.dto

import java.time.LocalDateTime
import java.util.*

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
    var serviceId: UUID?
    var serviceCode: String?
    var serviceName: String?
    var orderAt: LocalDateTime?
}
