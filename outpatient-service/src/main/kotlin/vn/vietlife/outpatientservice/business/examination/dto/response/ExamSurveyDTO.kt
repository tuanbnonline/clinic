package vn.vietlife.outpatientservice.business.examination.dto.response

data class ExamSurveyDTO(
    var registerId: Long,
    var patientId: Long,
    var surveyResponseId: Long,
    var answers: List<SurveyAnswerRequestDTO>
)

data class SurveyAnswerRequestDTO(
    var customText: String? = null,
    var optionId: List<Long>? = null,
    var questionId: Long,
)