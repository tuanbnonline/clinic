package vn.vietlife.outpatientservice.business.cls.dto

interface TestResultSearchResponse {
    var sid: String?
    var pid: String?
    var patientName: String?
    var serviceGroupCode: String?
    val registerOrderNumber: String?
}