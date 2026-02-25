package vn.vietlife.utils.feign.dto.response.register

import java.util.UUID

class PrescribedServiceFeignResponse {
    var registerServiceId: UUID? = null
    var registerOrderId: UUID? = null
    var registerOrderNumber: String? = null
    var serviceId: UUID? = null
    var serviceGroupId: UUID? = null
    var deptService: UUID? = null
    var separatePrint: Boolean? = null
}