package vn.vietlife.outpatientservice.business.cls.dto

class OtherTestResultSearch(
    var registerCode: String? = null,
    var registerOrderNumber: String? = null,
//    val serviceGroupId: Long? = null,
    var serviceGroupCode: List<String>? = null
)

interface OtherResultSearchResponse {
    var serviceName: String?
    var patientName: String?
    val serviceGroupId: Long?
    var serviceGroupCode: String?
    val registerOrderNumber: String?
}