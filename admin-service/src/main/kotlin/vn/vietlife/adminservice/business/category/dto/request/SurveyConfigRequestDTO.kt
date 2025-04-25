package vn.vietlife.adminservice.business.category.dto.request

import vn.vietlife.adminservice.business.category.entity.SurveyQuestion

data class SurveyConfigRequestDTO(
    val surveyId: Long,
    var questions: List<SurveyQuestionRequestDTO> = mutableListOf(),
)

data class SurveyQuestionRequestDTO(
    var id: Long? = null,
    var content: String? = null,
    var questionType: SurveyQuestion.QuestionType,
    var required: Boolean? = false,
    var orderNum: Int? = null,
    var options: List<SurveyOptionRequestDTO>? = null,
    var allowCustom: Boolean? = null,
)

data class SurveyOptionRequestDTO(
    var id: Long? = null,
    var label: String? = null,
    var content: String? = null,
    var orderNum: Int? = null,
    var isCustom: Boolean? = null,
)