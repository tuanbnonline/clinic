package vn.vld.business.system

class ServiceRefRangeDTO {
    var age: Int? = null
    var sex: String? = null
    var serviceParameters: List<ServiceParameter> = emptyList()
}

class ServiceParameter {
    var serviceId: Long? = null
    var parameterId: Long? = null
    var value: String? = null
    var unit: String? = null
    var referenceRange: String? = null //Cho Response
    var abnormalFlag: String? = null //Cho Response
}

