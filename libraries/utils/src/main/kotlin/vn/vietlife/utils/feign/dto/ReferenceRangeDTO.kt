package vn.vietlife.utils.feign.dto

import java.util.UUID

class ReferenceRangeFeignRequest {
    var age: Int? = null
    var sex: String? = null
    var serviceParameters: List<ServiceParameterFeignRequest>? = emptyList()
}

class ServiceParameterFeignRequest {
    var serviceId: UUID? = null
    var parameterId: UUID? = null
}

class ReferenceRangeFeignResponse {
    var serviceId: UUID? = null
    var parameterId: UUID? = null
    var referenceRange: String? = null
    var unit: String? = null
}