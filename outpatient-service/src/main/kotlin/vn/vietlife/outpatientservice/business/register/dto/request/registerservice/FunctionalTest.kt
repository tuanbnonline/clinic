package vn.vietlife.outpatientservice.business.register.dto.request.registerservice

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.outpatientservice.business.register.constants.FeeStatus
import vn.vietlife.outpatientservice.business.register.constants.TypeCategory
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
    var feeStatus: FeeStatus = FeeStatus.PAID,
    var status: RegisterServiceStatus = RegisterServiceStatus.PENDING_EXECUTION,
) {
}