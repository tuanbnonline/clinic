package vn.vietlife.outpatientservice.business.examination.dto.response

import vn.vietlife.core.constant.ExamPrescriptionStatus
import vn.vietlife.outpatientservice.business.examination.dto.response.projection.ConclusionPrescriptionDetailProjection
import vn.vietlife.utils.feign.dto.response.ExamResponse
import java.util.*

data class ConclusionPrescriptionResponse(
    var id: UUID? = null,
    var code: String? = null,
    var pharmaType: UUID? = null,
    var storageId: UUID? = null,
    var note: String? = null,
    var status: ExamPrescriptionStatus? = null,
    var details: List<ConclusionPrescriptionDetailProjection>? = ArrayList(),
    var exam: ExamResponse = ExamResponse(),
)

