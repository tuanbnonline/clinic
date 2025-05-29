package vn.vietlife.outpatientservice.business.examination.dto.response

import vn.vietlife.outpatientservice.business.examination.entity.ExamOverviewReasonEntity

data class ExamOverviewReasonDTO(
    var examId: Long? = null,
    var reasonId: Long? = null,
) {
    constructor(reason: ExamOverviewReasonEntity) : this(
        reason.examId,
        reason.reasonId,
    )
}