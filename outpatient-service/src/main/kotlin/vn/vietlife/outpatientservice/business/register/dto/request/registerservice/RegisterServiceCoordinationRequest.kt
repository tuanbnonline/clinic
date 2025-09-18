package vn.vietlife.outpatientservice.business.register.dto.request.registerservice

import com.fasterxml.jackson.annotation.JsonIgnore
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import java.util.*

data class RegisterServiceCoordinationRequest(
    @JsonIgnore
    var siteId: UUID? = null,
    val serviceGroupId: UUID? = null,
    val areaId: UUID? = null,
    var serviceTypeId: UUID? = null,
    @JsonIgnore
    var status: RegisterServiceStatus = RegisterServiceStatus.PENDING_EXECUTION,
) {
}