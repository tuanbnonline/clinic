package vn.vietlife.outpatientservice.business.lis.lis_test_result.dto

import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeaderStatus
import java.util.*

class OtherTestResultSearch(
    var registerCode: String? = null,
    var registerOrderNumber: String? = null,
//    val serviceGroupId: UUID? = null,
    var serviceGroupCode: List<String>? = listOf(),
    var resultHeaderStatus: String? = null,
    var isOutService: Boolean = false
)

interface OtherResultSearchResponse {
    val serviceId: UUID?
    var serviceName: String?
    val pid: String?
    var patientName: String?
    val serviceGroupId: UUID?
    var serviceGroupCode: String?
    val registerOrderNumber: String?
}