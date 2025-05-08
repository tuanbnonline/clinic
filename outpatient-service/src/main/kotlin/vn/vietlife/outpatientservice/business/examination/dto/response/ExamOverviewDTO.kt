package vn.vietlife.outpatientservice.business.examination.dto.response

import vn.vietlife.outpatientservice.business.examination.entity.ExamIcdEntity
import vn.vietlife.outpatientservice.business.examination.entity.ExamOverviewEntity

data class ExamOverviewDTO(
    var id: Long? = null,
//    var reasonId: Long? = null,
    var reasonOther: String? = null,
    var pathologicalProcess: String? = null,
    var compPhysicalExam: String? = null,
    var systemicExamination: String? = null,
    var preliminaryDiagnosis: String? = null,
    var icds: List<ExamIcdDTO>?,
    var reasons: List<Long>?
) {
    constructor(examOverview: ExamOverviewEntity) : this(
        examOverview.id,
//        examOverview.reasonId,
        examOverview.reasonOther,
        examOverview.pathologicalProcess,
        examOverview.compPhysicalExam,
        examOverview.systemicExamination,
        examOverview.preliminaryDiagnosis,
        ArrayList(),
        ArrayList()
    )
}

data class ExamIcdDTO(
    var isPrimary: Boolean? = null,
    var icdId: Long? = null,
    var icdCode: String? = null,
    var icdContent: String? = null,
) {
    constructor(icd: ExamIcdEntity) : this(
        isPrimary = icd.isPrimary,
        icdId = icd.icdId,
        icdCode = icd.icdCode,
        icdContent = icd.icdContent,
    )
}