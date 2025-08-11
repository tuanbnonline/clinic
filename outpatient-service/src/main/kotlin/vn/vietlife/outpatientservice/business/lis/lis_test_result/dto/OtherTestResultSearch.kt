package vn.vietlife.outpatientservice.business.lis.lis_test_result.dto

class OtherTestResultSearch(
    var registerCode: String? = null,
    var registerOrderNumber: String? = null,
//    val serviceGroupId: Long? = null,
    var serviceGroupCode: List<String>? = listOf()
)

interface OtherResultSearchResponse {
    val serviceId: Long?
    var serviceName: String?
    val pid: Long?
    var patientName: String?
    val serviceGroupId: Long?
    var serviceGroupCode: String?
    val registerOrderNumber: String?
}