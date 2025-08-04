package vn.vietlife.outpatientservice.business.radiology

import java.time.LocalDateTime

class RadiologyWaitingSearch {
    var registerCode: String? = null
    var registerOrderNumber: String? = null
    var patientName: String? = null
    var fromDateOfBirth: LocalDateTime? = null
    var toDateOfBirth: LocalDateTime? = null
}

class RadiologyWaitingSearchResponse{
    var registerCode: String? = null
    var registerOrderNumber: String? = null
    var patientName: String? = null
    var fromDateOfBirth: LocalDateTime? = null
    var toDateOfBirth: LocalDateTime? = null
}
