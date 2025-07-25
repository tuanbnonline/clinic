package vn.vietlife.outpatientservice.business.cls.dto

class OtherResultSearch(
    val registerCode: String,
    val registerOrderNumber: String?,
    val serviceGroupCode: String?
)

interface OtherResultSearchResponse {
    var serviceName: String?
    var patientName: String?
    var serviceGroupCode: String?
    val registerOrderNumber: String?
}