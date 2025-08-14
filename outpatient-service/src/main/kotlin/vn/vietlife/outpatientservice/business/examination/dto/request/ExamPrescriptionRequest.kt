package vn.vietlife.outpatientservice.business.examination.dto.request

import vn.vietlife.core.constant.ExamPrescriptionStatus
import java.util.*

data class ExamPrescriptionRequest(
    var storageId: UUID? = null,
    var note: String? = null,
    var status: ExamPrescriptionStatus? = ExamPrescriptionStatus.PENDING,
    var detail: List<ExamPrescriptionDetailRequest>? = ArrayList(),
) {
}


