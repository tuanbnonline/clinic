package vn.vietlife.outpatientservice.business.examination.dto.response

import vn.vietlife.outpatientservice.business.examination.entity.ExamOverviewEntity

data class ExamOverviewDTO(
    var id: Long? = null,
    var reasonOther: String? = null,
    var pathologicalProcess: String? = null,
    var compPhysicalExam: String? = null,
    var systemicExamination: String? = null,
    var preliminaryDiagnosis: String? = null,
    var icds: List<ExamIcdDTO>?,
    var reasons: List<Long>?
) {
    constructor(examOverview: ExamOverviewEntity, icds: List<ExamIcdDTO>?, reasons: List<Long>?) : this(
        id = examOverview.id,
        reasonOther = examOverview.reasonOther,
        pathologicalProcess = examOverview.pathologicalProcess,
        compPhysicalExam = examOverview.compPhysicalExam,
        systemicExamination = examOverview.systemicExamination,
        preliminaryDiagnosis = examOverview.preliminaryDiagnosis,
        icds = icds,
        reasons = reasons
    )
}

