package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.SurveyOption
import vn.vietlife.adminservice.business.category.entity.SurveyQuestion

data class SurveyConfigResponseDTO(
    val surveyId: Long,
    var questions: List<SurveyQuestionResponseDTO> = mutableListOf(),
    var surveyName: String? = null,
)

data class SurveyQuestionResponseDTO(
    var id: Long? = null,
    var content: String? = null,
    var questionType: SurveyQuestion.QuestionType,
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
    var id: Long? = null,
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