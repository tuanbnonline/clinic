package vn.vietlife.adminservice.business.category.dto.request

data class SurveyResponseRequestDTO(
    var answers: List<SurveyAnswerRequestDTO> = mutableListOf(),
    var surveyId: Long,
    var customerName: String? = null,
    var phoneNumber: String? = null,
)

data class SurveyAnswerRequestDTO(
    var customText: String? = null,
    var optionId: List<Long?>? = null,
    var questionId: Long,
)

