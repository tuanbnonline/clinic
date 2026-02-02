package vn.vietlife.utils.feign.dto.request.paraclinical

import java.util.UUID

class PrescribedServiceFeignRequest(
    var patientId: UUID? = null,
    var registerId: UUID? = null,
    var serviceTypeCode: String? = null,
    var serviceGroupId: UUID? = null,
    var serviceGroupCode: String? = null,
    var serviceId: UUID? = null,
    var serviceCode: String? = null,
    var testParameter: Boolean? = null,
    var separatePrint: Boolean? = null,
    var registerServiceId: UUID? = null,
    var registerOrderId: UUID? = null,
    var registerOrderNumber: String? = null,
    var deptOrder: UUID? = null,
    var userOrder: UUID? = null,
    var deptService: UUID? = null,
    var isSentOut: Boolean? = false,
)

class DeletedServiceFeignRequest {
    var registerServiceId: UUID? = null
    var registerOrderId: UUID? = null
    var serviceTypeCode: String? = null
    var serviceGroupId: UUID? = null
    var serviceGroupCode: String? = null
}