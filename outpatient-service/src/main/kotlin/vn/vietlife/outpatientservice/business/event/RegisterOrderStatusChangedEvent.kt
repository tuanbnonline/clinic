package vn.vietlife.outpatientservice.business.event

import vn.vietlife.outpatientservice.business.register.entity.RegisterOrderEntity
import vn.vietlife.outpatientservice.business.register.entity.RegisterServiceEntity

class RegisterOrderExecutedEvent(
    var registerOrderNumber: String
) {
    val status: RegisterOrderEntity.RegisterOrderStatus = RegisterOrderEntity.RegisterOrderStatus.EXECUTED
}

class RegisterServiceExecutedEvent(
    var registerOrderNumber: String
) {
    val status: RegisterServiceEntity.RegisterServiceStatus = RegisterServiceEntity.RegisterServiceStatus.EXECUTED
}
