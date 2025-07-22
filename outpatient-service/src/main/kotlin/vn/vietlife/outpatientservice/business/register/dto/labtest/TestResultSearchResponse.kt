package vn.vietlife.outpatientservice.business.register.dto.labtest

interface TestResultSearchResponse {
    var sid: String?
    var pid: String?
    var patientName: String?
    val registerOrderNumber: String?
}