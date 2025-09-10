package vn.vietlife.outpatientservice.business.register.dto.request.registerservice

import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import java.util.*

data class RegisterServiceCoordinationRequest(
    var siteId: UUID,
    val serviceGroupId: UUID?,
    val areaId: UUID?,
    var status: RegisterServiceStatus = RegisterServiceStatus.PENDING_EXECUTION,
) {
}