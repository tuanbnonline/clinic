package vn.vietlife.paraclinicalservice.lab.event

import java.util.UUID

//Cap nhat Đã thực hiện
class RegisterOrderExecutingEvent(
    val registerOrderId: List<UUID>
)

//Cap nhat Đã thực hiện
class RegisterOrderExecutedEvent(
    val registerOrderId: UUID
)

//Cap nhat NoiGui, Nguoi Gui
class RegisterOrderSendOutUpdatedEvent(
    var registerOrderNumber: String,
    var deptSendOut: UUID,
)

//Chuyen Phieu CD Qua Gui Ngoai
class MoveRegisterOrderSendOutEvent(
    val registerOrderNumber: String
)