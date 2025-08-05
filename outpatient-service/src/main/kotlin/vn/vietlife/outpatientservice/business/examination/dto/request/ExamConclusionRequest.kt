package vn.vietlife.outpatientservice.business.examination.dto.request

import vn.vietlife.outpatientservice.business.examination.dto.ExamConclusionPayload

data class ExamConclusionRequest(
    var prescription: ExamPrescriptionRequest? = null,
) : ExamConclusionPayload() {

}