package vn.vietlife.outpatientservice.business.register.dto.request.registerservice

import java.util.*

data class RegisterServiceRequestCancel(
    var siteId: UUID? = null,
    val registerId: UUID? = null,
    val patientId: UUID? = null,
    var requestCancel: Boolean = false,
)