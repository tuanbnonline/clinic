package vn.vietlife.outpatientservice.business.examination.dto.request

import vn.vietlife.outpatientservice.business.examination.dto.response.ExamConclusionPayload

data class ExamConclusionRequest(
    var prescription: ConclusionPrescriptionRequest? = null,
) : ExamConclusionPayload() {

}