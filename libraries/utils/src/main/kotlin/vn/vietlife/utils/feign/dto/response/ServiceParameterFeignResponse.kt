package vn.vietlife.utils.feign.dto.response

import java.util.*

data class ServiceParameterFeignResponse(
    var id: UUID? = null,
    var serviceGroupId: UUID? = null,
    var serviceId: UUID? = null,
    var parameterCode: String? = null,
    var parameterName: String? = null,
    var unit: String? = null,
    var orderNum: Int? = null,
)