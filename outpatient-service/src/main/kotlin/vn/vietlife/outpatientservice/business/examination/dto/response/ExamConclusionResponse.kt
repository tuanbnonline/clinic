package vn.vietlife.outpatientservice.business.examination.dto.response

import vn.vietlife.outpatientservice.business.examination.dto.ExamConclusionPayload

data class ExamConclusionResponse(
    var prescription: ConclusionPrescriptionResponse? = null,
) : ExamConclusionPayload() {

}