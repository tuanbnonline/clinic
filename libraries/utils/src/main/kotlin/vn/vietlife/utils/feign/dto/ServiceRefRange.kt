package vn.vietlife.utils.feign.dto

import vn.vietlife.core.constant.lis.LisAbnormalFlag
import vn.vietlife.core.constant.lis.LisTypeData
import java.util.UUID


class RefRangeServiceParameterFeignRequest {
    var age: Int? = null
    var sex: String? = null
    var serviceParameters: List<ServiceParameterFeignRequest>? = emptyList()
}

open class ServiceParameterFeignRequest {
    var serviceId: UUID? = null
    var parameterId: UUID? = null
    var value: String? = null
}

class RefRangeServiceParameterFeignResponse {
    var serviceId: UUID? = null
    var parameterId: UUID? = null
    var value: String? = null
    var unit: String? = null
    var typeData: LisTypeData? = null
    var referenceRange: String? = null
    var abnormalFlag: LisAbnormalFlag? = null
}
class ServiceAnalyzerRefPatientResponse {
    var parameterId: UUID? = null
    var parameterCode: String? = null
    var serviceId: UUID? = null
    var unit: String? = null
    var typeData: LisTypeData? = null
    var referenceRange: String? = null
}