package vn.vld.business.system.ref_range

import vn.vld.business.system.entity.ReferenceRangeValue
import vn.vld.shared.AbnormalFlag
import vn.vld.shared.ResultValueType
import java.util.*

class CreateOrUpdateServiceParameter {
    var serviceId: UUID? = null

    var servicesCode: String? = null

    var parameterId: UUID? = null

    var parameterCode: String? = null

    var unit: String? = null

    var typeData: ResultValueType? = null

    var splitData: Boolean = false

    var generateValue: String? = null

    var generateRange: ReferenceRangeValue? = null

    var maleRange: ReferenceRangeValue? = null

    var femaleRange: ReferenceRangeValue? = null

    var childRange: ReferenceRangeValue? = null

    var description: String? = null

    var isActive: Boolean = false
}


class ServiceRefRangeRequest {
    var age: Int? = null
    var sex: String? = null
    var serviceParameters: List<ServiceParameterRequest>? = emptyList()
}

class ServiceParameterRequest {
    var serviceId: UUID? = null
    var parameterId: UUID? = null
    var value: String? = null
    var unit: String? = null
    var typeDate: ResultValueType? = null
    var referenceRange: String? = null //Cho Response
    var abnormalFlag: AbnormalFlag? = null //Cho Response
}
