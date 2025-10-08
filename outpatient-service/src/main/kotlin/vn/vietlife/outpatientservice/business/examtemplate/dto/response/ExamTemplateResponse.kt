package vn.vietlife.outpatientservice.business.examtemplate.dto.response

import java.util.*

data class ExamTemplateResponse(
    var id: UUID? = null,
    var name: String? = null,
    var code: String? = null,
    var serviceId: UUID? = null,
    var owner: UUID? = null,
    var isPublic: Boolean? = true,
    var note: String? = null,

    var general: ExamTemplateGeneralResponse = ExamTemplateGeneralResponse(),
    var specialized: ExamTemplateSpecializedResponse = ExamTemplateSpecializedResponse(),
)

data class ExamTemplateGeneralResponse(
    var reasonId: UUID? = null,
    var reasonOther: String? = null,
    var pathologicalProcess: String? = null,
    var compPhysicalExam: String? = null,
    var systemicExamination: String? = null,
    var preliminaryDiagnosis: String? = null,
    var icds: List<ExamIcdTemplateResponse> = emptyList(),
) {

}

data class ExamTemplateSpecializedResponse(
    var id: UUID? = null,
)

data class ExamIcdTemplateResponse(
    var id: UUID? = null,
    var icdId: UUID? = null,
    var icdCode: String? = null,
    var icdContent: String? = null,
    var isPrimary: Boolean? = false,
) {

}