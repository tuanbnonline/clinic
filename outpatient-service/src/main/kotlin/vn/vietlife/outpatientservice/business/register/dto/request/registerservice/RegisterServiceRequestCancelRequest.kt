package vn.vietlife.outpatientservice.business.register.dto.request.registerservice

import org.springframework.web.multipart.MultipartFile
import java.util.*

data class RegisterServiceRequestCancelRequest(
    var registerServiceId: UUID,
    var cancelReasonId: UUID? = null,
    var cancelDescription: String? = null,
    var cancelAttachmentId: UUID? = null,
    var cancelAttachment: MultipartFile? = null,
    var cancelUserId: UUID,
)