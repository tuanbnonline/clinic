package vn.vietlife.customerservice.business.surveyanswer.dto.request

import java.util.*

data class SurveyResponseRequestDTO(
    var answers: List<SurveyAnswerRequestDTO> = mutableListOf(),
    var surveyId: UUID,
    var customerName: String? = null,
    var phoneNumber: String? = null,
)

data class SurveyAnswerRequestDTO(
    var customText: String? = null,
    var optionId: List<UUID?>? = null,
    var questionId: UUID,
)

