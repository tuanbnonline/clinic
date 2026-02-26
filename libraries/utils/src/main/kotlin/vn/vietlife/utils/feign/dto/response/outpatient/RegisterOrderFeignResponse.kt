package vn.vietlife.utils.feign.dto.response.outpatient

import vn.vietlife.core.constant.outpatient.RegisterOrderPaymentStatus
import vn.vietlife.core.constant.outpatient.RegisterOrderStatus
import java.io.Serializable
import java.util.*


class RegisterOrderFeignResponse : Serializable {
    var id: UUID? = null
    var regNum: String? = null
    var patientId: UUID? = null
    var registerId: UUID? = null
    var examId: UUID? = null
    var registerOrderNumber: String? = null
    var isOutService: Boolean? = false
    var deptSendOut: UUID? = null
    var userSendOut: UUID? = null
    var serviceTypeId: UUID? = null
    var serviceGroupId: UUID? = null
    var deptOrder: UUID? = null
    var deptService: UUID? = null
    var userOrder: UUID? = null
    var scope: String? = null
    var status: RegisterOrderStatus? = null
    var paymentStatus: RegisterOrderPaymentStatus? = null
    var userAdditional: UUID? = null // sys_employee_specialty -> employeeId, sys_employee.id
    var specialityAdditional: UUID? = null
    var siteId: UUID? = null
}