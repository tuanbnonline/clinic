package vn.vietlife.outpatientservice.business.examination.dto.response

import vn.vietlife.core.constant.ExamPrescriptionStatus
import vn.vietlife.outpatientservice.business.examination.dto.response.projection.ConclusionPrescriptionDetailProjection
import java.util.*

data class ConclusionPrescriptionResponse(
    var id: UUID? = null,
    var code: String? = null,
    var pharmaType: UUID? = null,
    var storageId: UUID? = null,
    var note: String? = null,
    var status: ExamPrescriptionStatus? = null,
    var detail: List<ConclusionPrescriptionDetailProjection>? = ArrayList(),
) {
}

