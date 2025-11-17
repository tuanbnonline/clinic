package vn.vietlife.outpatientservice.business.examination.dto.response

import vn.vietlife.outpatientservice.business.examination.dto.response.projection.ExamReasonProjection
import vn.vietlife.outpatientservice.business.examination.entity.ExamOverviewEntity
import java.util.*

data class ExamOverviewResponse(
    var id: UUID? = null,
    var reasonOther: String? = null,
//    var pathologicalProcess: String? = null,
    var pastMedicalHistory: String? = null,
    var presentIllnessHistory: String? = null,
    var compPhysicalExam: String? = null,
    var systemicExamination: String? = null,
    var preliminaryDiagnosis: String? = null,
    var icds: List<ExamIcdResponse>?,
    var reasons: List<ExamReasonResponse>?
) {
    constructor(examOverview: ExamOverviewEntity, icds: List<ExamIcdResponse>?, reasons: List<ExamReasonProjection>?) : this(
        id = examOverview.id,
        reasonOther = examOverview.reasonOther,
//        pathologicalProcess = examOverview.pathologicalProcess,
        pastMedicalHistory = examOverview.pastMedicalHistory,
        presentIllnessHistory = examOverview.presentIllnessHistory,
        compPhysicalExam = examOverview.compPhysicalExam,
        systemicExamination = examOverview.systemicExamination,
        preliminaryDiagnosis = examOverview.preliminaryDiagnosis,
        icds = icds,
        reasons = reasons?.map { ExamReasonResponse(it) }
    )
}

