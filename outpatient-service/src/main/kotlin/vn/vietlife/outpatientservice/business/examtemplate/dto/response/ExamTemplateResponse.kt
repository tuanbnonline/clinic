package vn.vietlife.outpatientservice.business.examtemplate.dto.response

import vn.vietlife.outpatientservice.business.examination.dto.response.ExamReasonResponse
import java.util.*

data class ExamTemplateResponse(
    var id: UUID? = null,
    var name: String? = null,
    var code: String? = null,
    var serviceId: UUID? = null,
    var protocolId: UUID? = null,
    var owner: UUID? = null,
    var isPublic: Boolean? = true,
    var note: String? = null,

    var general: ExamTemplateGeneralResponse = ExamTemplateGeneralResponse(),
    var specialized: ExamTemplateSpecializedResponse = ExamTemplateSpecializedResponse(),
)

data class ExamTemplateGeneralResponse(
    var reasonIds: List<UUID> = listOf(),
    var reasonOther: String? = null,
//    var pathologicalProcess: String? = null,
    var pastMedicalHistory: String? = null,
    var presentIllnessHistory: String? = null,
    var compPhysicalExam: String? = null,
    var systemicExamination: String? = null,
    var preliminaryDiagnosis: String? = null,
    var icds: List<ExamIcdTemplateResponse> = emptyList(),
    var reasons: List<ExamReasonResponse> = emptyList(),
) {

}

data class ExamTemplateSpecializedResponse(
    var items: List<ExamTemplateSpecializedItemResponse> = emptyList(),
)

data class ExamIcdTemplateResponse(
    var id: UUID? = null,
    var icdId: UUID? = null,
    var icdCode: String? = null,
    var icdContent: String? = null,
    var isPrimary: Boolean? = false,
) {

}

data class ExamTemplateSpecializedItemResponse(
    var id: UUID? = null,
    var protocolConfigId: UUID? = null,
    var data: Boolean? = null,
    var textNote: String? = null,
)
