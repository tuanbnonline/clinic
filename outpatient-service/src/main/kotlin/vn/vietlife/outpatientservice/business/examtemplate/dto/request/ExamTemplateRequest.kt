package vn.vietlife.outpatientservice.business.examtemplate.dto.request

import vn.vietlife.outpatientservice.business.examtemplate.entity.ExamIcdTemplate
import vn.vietlife.outpatientservice.business.examtemplate.entity.ExamOverviewReasonTpl
import vn.vietlife.outpatientservice.business.examtemplate.entity.ExamOverviewTemplate
import java.util.*

data class ExamTemplateRequest(
    var id: UUID? = null,
    var name: String? = null,
    var code: String? = null,
    var serviceId: UUID? = null,
    var owner: UUID? = null,
    var isPublic: Boolean? = true,
    var note: String? = null,
    var protocolId: UUID? = null,
    var general: ExamTemplateGeneralRequest = ExamTemplateGeneralRequest(),
    var specialized: ExamTemplateSpecializedRequest = ExamTemplateSpecializedRequest(),
)

data class ExamTemplateGeneralRequest(
    var reasonIds: List<UUID>? = listOf(),
    var reasonOther: String? = null,
//    var pathologicalProcess: String? = null,
    var pastMedicalHistory: String? = null,
    var presentIllnessHistory: String? = null,
    var compPhysicalExam: String? = null,
    var systemicExamination: String? = null,
    var preliminaryDiagnosis: String? = null,
    var icds: MutableList<ExamIcdTemplateRequest>? = mutableListOf(),
) {
    fun toExamOverviewTemplate(): ExamOverviewTemplate {
        return ExamOverviewTemplate(
            reasonOther = this.reasonOther,
//            pathologicalProcess = this.pathologicalProcess,
            pastMedicalHistory = this.pastMedicalHistory,
            presentIllnessHistory = this.presentIllnessHistory,
            compPhysicalExam = this.compPhysicalExam,
            systemicExamination = this.systemicExamination,
            preliminaryDiagnosis = this.preliminaryDiagnosis,
        )
    }

    fun toExamOverviewReasonTpl(): List<ExamOverviewReasonTpl> {
        return (this.reasonIds ?: listOf()).map {
            ExamOverviewReasonTpl(
                reasonId = it,
            )
        }
    }
}

data class ExamIcdTemplateRequest(
    var id: UUID? = null,
    var icdId: UUID? = null,
    var icdCode: String? = null,
    var icdContent: String? = null,
    var isPrimary: Boolean? = false,
) {
    fun toExamIcdTemplate(): ExamIcdTemplate? {
        if (icdCode == null) return null
        return ExamIcdTemplate(
            id = id,
            icdId = icdId,
            icdCode = icdCode,
            icdContent = icdContent,
            isPrimary = isPrimary,
        )
    }
}


data class ExamTemplateSpecializedRequest(
    var items: MutableList<ExamTemplateSpecializedItemRequest> = mutableListOf(),

    )

data class ExamTemplateSpecializedItemRequest(
    var id: UUID? = null,
    var protocolConfigId: UUID? = null,
    var data: Boolean? = null,
    var textNote: String? = null,
)
