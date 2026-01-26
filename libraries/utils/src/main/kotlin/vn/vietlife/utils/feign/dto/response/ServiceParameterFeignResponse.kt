package vn.vietlife.utils.feign.dto.response

import vn.vietlife.core.constant.lis.LisTypeData
import java.util.*

data class ServiceParameterFeignResponse(
    var id: UUID? = null,
    var serviceGroupId: UUID? = null,
    var serviceId: UUID? = null,
    var parameterCode: String? = null,
    var parameterName: String? = null,
    var typeData: LisTypeData? = null,
    var orderNum: Int? = null,
)