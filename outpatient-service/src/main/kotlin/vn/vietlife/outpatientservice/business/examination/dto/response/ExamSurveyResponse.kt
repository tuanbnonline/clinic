package vn.vietlife.outpatientservice.business.examination.dto.response

import java.util.*

data class ExamSurveyDTO(
    var registerId: UUID,
    var patientId: UUID,
    var surveyId: UUID?,
    var surveyResponseId: UUID?,
    var hasSurvey: Boolean = true,
    var answers: List<SurveyAnswerRequestDTO>
)

data class SurveyAnswerRequestDTO(
    var customText: String? = null,
    var optionId: List<UUID>? = null,
    var questionId: UUID,
)