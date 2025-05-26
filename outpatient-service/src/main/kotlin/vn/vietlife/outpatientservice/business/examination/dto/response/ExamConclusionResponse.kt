package vn.vietlife.outpatientservice.business.examination.dto.response

data class ExamConclusionResponse(
    var prescription: ConclusionPrescriptionResponse? = null,
) : ExamConclusionPayload() {

}