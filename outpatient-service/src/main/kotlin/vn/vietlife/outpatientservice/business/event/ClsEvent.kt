package vn.vietlife.outpatientservice.business.event

import java.util.*

open class ClsPrescribedServiceEvent(
    val prescribedServices: List<LisPrescribedServiceEvent>
)

open class ClsPrescribedService(
    var patientId: UUID? = null,
    var registerId: UUID? = null,
    var serviceTypeCode: String? = null,
    var serviceGroupId: UUID? = null,
    var serviceGroupCode: String? = null,
    var serviceId: UUID? = null,
    var serviceCode: String? = null,
    var testParameter: Boolean? = null,
    var separatePrint: Boolean? = null,
    var registerServiceId: UUID? = null,
    var registerOrderId: UUID? = null,
    var registerOrderNumber: String? = null,
    var deptOrder: UUID? = null,
    var userOrder: UUID? = null,
    var deptService: UUID? = null,
    var resultHeaderId: UUID? = null,
)