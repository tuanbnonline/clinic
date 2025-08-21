package vn.vietlife.outpatientservice.business.examination.dto.response

import org.springframework.data.domain.Page
import vn.vietlife.core.constant.ExamPrescriptionStatus
import vn.vietlife.core.constant.ExamPrescriptionType
import vn.vietlife.outpatientservice.business.examination.dto.response.projection.ConsumablePrescriptionDetailProjection
import java.util.*

data class ExamConsumableResponse(
    var id: UUID? = null,
    var code: String? = null,
    var type: ExamPrescriptionType? = null,
    var storageId: UUID? = null,
    var note: String? = null,
    var status: ExamPrescriptionStatus? = null,
    var detail: Page<ConsumablePrescriptionDetailProjection>? = Page.empty(),
)