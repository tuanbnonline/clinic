package vn.vietlife.outpatientservice.business.event

open class ClsPrescribedServiceEvent(
    val prescribedServices: List<LisPrescribedServiceEvent>
)

open class ClsPrescribedService(
    var patientId: Long? = null,
    var registerId: Long? = null,
    var serviceGroupId: Long? = null,
    var serviceGroupCode: String? = null,
    var serviceId: Long? = null,
    var serviceCode: String? = null,
    var testParameter: Boolean = false,
    var registerServiceId: Long? = null,
    var registerOrderId: Long? = null,
    var registerOrderNumber: String? = null,
    var deptOrder: Long? = null,
    var userOrder: Long? = null,
    var resultHeaderId: Long? = null,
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
    val registerOrderId: Long
)

class RegisterServiceExecutedEvent(
    val registerOrderId: Long
)

