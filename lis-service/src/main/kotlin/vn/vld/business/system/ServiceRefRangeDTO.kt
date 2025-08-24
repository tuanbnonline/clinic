package vn.vld.business.system

import java.util.*

class ServiceRefRangeDTO {
    var age: Int? = null
    var sex: String? = null
    var serviceParameters: List<ServiceParameter> = emptyList()
}

class ServiceParameter {
    var serviceId: UUID? = null
    var parameterId: UUID? = null
    var value: String? = null
    var unit: String? = null
    var referenceRange: String? = null //Cho Response
    var abnormalFlag: String? = null //Cho Response
}

