package vn.vietlife.outpatientservice.business.register.dto.request.registerservice

import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.core.constant.payment.FeeStatus
import java.time.LocalDateTime
import java.util.*

data class RegisterServiceFunctionalTestRequest(
    var registerCode: String?,
    var registerOrderNumber: String?,
    var patientName: String?,
    var fromDateOfBirth: LocalDateTime?,
    var toDateOfBirth: LocalDateTime?,
    var deptOrder: UUID?,
    var fromDateOrder: LocalDateTime?,
    var toDateOrder: LocalDateTime?,
    var requestType: UUID?,
    var deptService: UUID?,
    var serviceGroupId: UUID?,
//    var feeStatus: FeeStatus = FeeStatus.PAID,
    var feeStatus: FeeStatus? = null,
    var statuses: List<String>? = null,
    var status: RegisterServiceStatus? = null

)