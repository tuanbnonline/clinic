package vn.vld.business.system

import vn.vld.shared.AbnormalFlag
import vn.vld.shared.ResultValueType
import java.util.*

class ServiceRefRangeDTO {
    var age: Int? = null
    var sex: String? = null
    var serviceParameters: List<ServiceParameterDTO>? = emptyList()
}

class ServiceParameterDTO {
    var serviceId: UUID? = null
    var parameterId: UUID? = null
    var value: String? = null
    var unit: String? = null
    var typeDate: ResultValueType? = null
    var referenceRange: String? = null //Cho Response
    var abnormalFlag: AbnormalFlag? = null //Cho Response
}

