package vn.vietlife.business.system.ref_range

import vn.vietlife.business.system.entity.ReferenceRangeValue
import vn.vietlife.shared.AbnormalFlag
import vn.vietlife.shared.TypeData
import java.util.*

open class LisServiceParameterRequest {
    var serviceId: UUID? = null

    var parameterId: UUID? = null

    var parameterCode: String? = null

    var parameterName: String? = null

    var unit: String? = null

    var typeData: TypeData? = null

    var splitData: Boolean = false

    var generateValue: String? = null

    var generateRange: ReferenceRangeValue? = null

    var maleRange: ReferenceRangeValue? = null

    var femaleRange: ReferenceRangeValue? = null

    var childRange: ReferenceRangeValue? = null

    var description: String? = null

    var isActive: Boolean = false
}

class LisServiceParameterResponse : LisServiceParameterRequest() {

}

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
    var typeData: TypeData? = null
    var referenceRange: String? = null
    var abnormalFlag: AbnormalFlag? = null
}