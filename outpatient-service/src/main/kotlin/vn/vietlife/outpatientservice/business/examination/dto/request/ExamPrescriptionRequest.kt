package vn.vietlife.outpatientservice.business.examination.dto.request

import vn.vietlife.core.constant.ExamPrescriptionStatus

data class ExamPrescriptionRequest(
    var storageId: Long? = null,
    var note: String? = null,
    var status: ExamPrescriptionStatus? = ExamPrescriptionStatus.PENDING,
    var detail: List<ExamPrescriptionDetailRequest>? = ArrayList(),
) {
}


