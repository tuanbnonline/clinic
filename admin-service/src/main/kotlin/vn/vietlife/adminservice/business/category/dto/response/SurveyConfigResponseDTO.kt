package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.SurveyOption
import vn.vietlife.adminservice.business.category.entity.SurveyQuestion
import vn.vietlife.core.constant.admin.QuestionType
import java.util.*

data class SurveyConfigResponseDTO(
    val surveyId: UUID,
    var questions: List<SurveyQuestionResponseDTO> = mutableListOf(),
    var surveyName: String? = null,
)

data class SurveyQuestionResponseDTO(
    var id: UUID? = null,
    var content: String? = null,
    var questionType: QuestionType,
    var required: Boolean? = false,
    var orderNum: Int? = null,
    var options: List<SurveyOptionResponseDTO>? = null,
    var allowCustom: Boolean? = false,
) {
    constructor(c: SurveyQuestion) : this(
        id = c.id,
        content = c.content,
        questionType = c.questionType!!,
        required = c.required,
        orderNum = c.orderNum,
        allowCustom = c.allowCustom,
    )

    constructor(c: SurveyQuestion, options: List<SurveyOptionResponseDTO>) : this(c) {
        this.options = options
    }
}

data class SurveyOptionResponseDTO(
    var id: UUID? = null,
    var label: String? = null,
    var content: String? = null,
    var orderNum: Int? = null,
    var isCustom: Boolean? = false,
) {
    constructor(c: SurveyOption) : this(
        id = c.id,
        label = c.label,
        content = c.content,
        orderNum = c.orderNum,
        isCustom = c.isCustom,
    )
}