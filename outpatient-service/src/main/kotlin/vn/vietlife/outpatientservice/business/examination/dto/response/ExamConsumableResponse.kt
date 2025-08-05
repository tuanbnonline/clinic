package vn.vietlife.outpatientservice.business.examination.dto.response

import vn.vietlife.outpatientservice.business.examination.constants.ExamPrescriptionStatus
import vn.vietlife.outpatientservice.business.examination.dto.response.projecttion.ConsumablePrescriptionDetailProjection

data class ExamConsumableResponse(
    var id: Long? = null,
    var code: String? = null,
    var pharmaType: Long? = null,
    var storageId: Long? = null,
    var note: String? = null,
    var status: ExamPrescriptionStatus? = null,
    var detail: List<ConsumablePrescriptionDetailProjection>? = ArrayList(),
)