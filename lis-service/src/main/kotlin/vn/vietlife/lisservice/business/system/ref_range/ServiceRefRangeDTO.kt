package vn.vietlife.lisservice.business.system.ref_range

import vn.vietlife.core.constant.lis.LisAbnormalFlag
import vn.vietlife.core.constant.lis.LisTypeData
import vn.vietlife.lisservice.business.system.entity.ReferenceRangeValue
import java.util.*

open class LisServiceParameterRequest {
    var serviceId: UUID? = null

    var parameterId: UUID? = null

    var parameterCode: String? = null

    var parameterName: String? = null

    var unit: String? = null

    var typeData: LisTypeData? = null

    var splitData: Boolean? = null

    var generateValue: String? = null

    var generateRange: ReferenceRangeValue? = null

    var maleRange: ReferenceRangeValue? = null

    var femaleRange: ReferenceRangeValue? = null

    var childRange: ReferenceRangeValue? = null

    var description: String? = null

    var isActive: Boolean = false

    var orderNum: Int? = null
}

class LisServiceParameterResponse : LisServiceParameterRequest()

class RefRangeServiceParameterRequest {
    var age: Int? = null
    var sex: String? = null
    var serviceParameters: List<ServiceParameterRequest>? = emptyList()
}

open class ServiceParameterRequest {
    var serviceId: UUID? = null
    var parameterId: UUID? = null
    var value: String? = null
}

class RefRangeServiceParameterResponse {
    var serviceId: UUID? = null
    var parameterId: UUID? = null
    var value: String? = null
    var unit: String? = null
    var typeData: LisTypeData? = null
    var referenceRange: String? = null
    var abnormalFlag: LisAbnormalFlag? = null
}