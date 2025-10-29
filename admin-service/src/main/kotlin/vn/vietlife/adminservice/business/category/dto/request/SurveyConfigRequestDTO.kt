package vn.vietlife.adminservice.business.category.dto.request

import vn.vietlife.core.constant.admin.QuestionType
import java.util.*

data class SurveyConfigRequestDTO(
    val surveyId: UUID,
    var questions: List<SurveyQuestionRequestDTO> = mutableListOf(),
)

data class SurveyQuestionRequestDTO(
    var id: UUID? = null,
    var content: String? = null,
    var questionType: QuestionType,
    var required: Boolean? = false,
    var orderNum: Int? = null,
    var options: List<SurveyOptionRequestDTO>? = null,
    var allowCustom: Boolean? = null,
)

data class SurveyOptionRequestDTO(
    var id: UUID? = null,
    var label: String? = null,
    var content: String? = null,
    var orderNum: Int? = null,
    var isCustom: Boolean? = null,
)