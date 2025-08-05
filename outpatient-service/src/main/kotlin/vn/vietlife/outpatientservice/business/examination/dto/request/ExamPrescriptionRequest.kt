package vn.vietlife.outpatientservice.business.examination.dto.request

import vn.vietlife.outpatientservice.business.examination.constants.ExamPrescriptionStatus

data class ExamPrescriptionRequest(
    var pharmaType: Long? = null,
    var storageId: Long? = null,
    var note: String? = null,
    var status: ExamPrescriptionStatus? = ExamPrescriptionStatus.PENDING,
    var detail: List<ExamPrescriptionDetailRequest>? = ArrayList(),
) {
}


