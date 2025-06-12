package vn.vietlife.outpatientservice.business.examination.dto.response

import vn.vietlife.outpatientservice.business.examination.constants.ExamPrescriptionStatus
import vn.vietlife.outpatientservice.business.examination.dto.response.projecttion.ConclusionPrescriptionDetailProjection

data class ConclusionPrescriptionResponse(
    var id: Long? = null,
    var code: String? = null,
    var pharmaType: Long? = null,
    var storageId: Long? = null,
    var note: String? = null,
    var status: ExamPrescriptionStatus? = null,
    var detail: List<ConclusionPrescriptionDetailProjection>? = ArrayList(),
) {
}

