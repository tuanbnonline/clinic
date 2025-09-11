package vn.vietlife.outpatientservice.business.register.dto.request.registerservice

import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.outpatientservice.business.register.constants.FeeStatus
import vn.vietlife.outpatientservice.business.register.constants.TypeCategory
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

data class RegisterServiceFunctionalTestRequest(
    var registerCode: String?,
    val registerOrderNumber: String?,
    val patientName: String?,
    val dateOfBirth: LocalDate?,
    val deptOrder: UUID?,
    val fromDateOrder: LocalDateTime?,
    val toDateOrder: LocalDateTime?,
    val requestType: UUID?,
    val deptService: UUID?,
    val serviceGroupId: UUID?,
    val feeStatus: FeeStatus = FeeStatus.PAID,
    val status: RegisterServiceStatus = RegisterServiceStatus.PENDING_EXECUTION,
    val typeCategory: String = TypeCategory.FUNCTIONAL_TEST,
) {
}