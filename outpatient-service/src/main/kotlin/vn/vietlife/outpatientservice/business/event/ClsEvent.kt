package vn.vietlife.outpatientservice.business.event

import java.util.*

open class ClsPrescribedServiceEvent(
    val prescribedServices: List<LisPrescribedServiceEvent>
)

open class ClsPrescribedService(
    var patientId: UUID? = null,
    var registerId: UUID? = null,
    var serviceGroupId: UUID? = null,
    var serviceGroupCode: String? = null,
    var serviceId: UUID? = null,
    var serviceCode: String? = null,
    var testParameter: Boolean = false,
    var registerServiceId: UUID? = null,
    var registerOrderId: UUID? = null,
    var registerOrderNumber: String? = null,
    var deptOrder: Long? = null,
    var userOrder: Long? = null,
    var resultHeaderId: UUID? = null,
)

//Chuyen Phieu CD Qua Gui Ngoai
class RegisterOrderMoveSendOutEvent(
    val registerOrderNumber: String
)

//Cap nhat NoiGui, Nguoi Gui
class RegisterOrderSendOutUpdatedEvent(
    var registerOrderNumber: String,
    var deptSendOut: Long,
    var userSendOut: Long
)


class RegisterOrderExecutedEvent(
    val registerOrderId: UUID
)

class RegisterServiceExecutedEvent(
    val registerOrderId: UUID
)

