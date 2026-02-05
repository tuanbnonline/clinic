package vn.vietlife.paraclinicalservice.lab.event

import java.util.UUID

class LabPrescribedService{
    var patientId: UUID? = null
    var registerId: UUID? = null
    var serviceTypeCode: String? = null
    var serviceGroupId: UUID? = null
    var serviceGroupCode: String? = null
    var registerOrderId: UUID? = null
    var registerOrderNumber: String? = null
    var serviceId: UUID? = null
    var serviceCode: String? = null
    var testParameter: Boolean? = null
    var separatePrint: Boolean? = null
    var registerServiceId: UUID? = null
    var deptOrder: UUID? = null
    var userOrder: UUID? = null
    var deptService: UUID? = null
    var isSentOut: Boolean? = false
}

//EVENT XN
class LabServicePrescribedEvent(
    val prescribedServices: List<LabPrescribedService>
)
