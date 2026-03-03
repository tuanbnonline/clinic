package vn.vietlife.outpatientservice.business.register.dto.request.registerservice

import java.util.*

data class RegisterServiceRequestCancelRequest(
    var registerServiceId: UUID,
    var cancelReasonId: UUID? = null,
    var cancelDescription: String? = null,
    var cancelAttachmentId: UUID? = null,
    var cancelUserId: UUID,
)