package vn.vietlife.utils.feign.dto.response

data class ServiceParameterFeignResponse(
    var id: Long? = null,
    var serviceGroupId: Long? = null,
    var serviceId: Long? = null,
    var servicesCode: String? = null,
    var parameterCode: String? = null,
    var parameterName: String? = null,
    var unit: String? = null,
)