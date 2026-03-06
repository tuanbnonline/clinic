package vn.vietlife.outpatientservice.business.register.dto.request.registerservice

import java.time.LocalDateTime
import java.util.*

data class RegisterServiceRequestCancel(
    var siteId: UUID? = null,
    val patientName: String? = null,
    val feeNumber: String? = null,
    var requestCancel: Boolean = true,
    var fromDateCancelAt: LocalDateTime?,
    var toDateCancelAt: LocalDateTime?,
)