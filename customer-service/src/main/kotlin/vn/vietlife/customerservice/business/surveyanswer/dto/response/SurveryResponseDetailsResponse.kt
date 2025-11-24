package vn.vietlife.customerservice.business.surveyanswer.dto.response

import vn.vietlife.core.constant.admin.QuestionType
import vn.vietlife.customerservice.business.surveyanswer.dto.projection.SurveyAnswerProjection
import vn.vietlife.utils.feign.dto.response.PatientFeignResponse
import java.util.*

data class SurveyResponseDetailsResponse(
    val customerName: String? = null,
    val phoneNumber: String? = null,
    val surveyId: UUID? = null,
    val surveyName: String? = null,
    var isConfirmed: Boolean? = null,
    val details: List<SurveyAnswerProjection>? = null,
    val linkedCustomer: PatientFeignResponse? = null,
)

data class SurveyAnswerResponse(
    var surveyResponseId: UUID? = null,
    //Câu hỏi
    var questionId: UUID? = null,
    var questionContent: String? = null,
    var questionType: QuestionType? = null,

    //Trả lời
    //Options
    var optionId: UUID? = null,
    var label: String? = null,
    var content: String? = null,

    //Trả lời khác
    var customText: String? = null,
) {
//    constructor(
//        surveyAnswer: SurveyAnswer? = null,
//        surveyQuestion: SurveyQuestion? = null,
//        surveyOption: SurveyOption? = null,
//    ) : this(
//        surveyResponseId = surveyAnswer?.surveyResponseId,
//        questionId = surveyAnswer?.questionId,
//        questionContent = surveyQuestion?.content,
//        questionType = surveyQuestion?.questionType,
//        optionId = surveyAnswer?.optionId,
//        label = surveyOption?.label,
//        content = surveyOption?.content,
//        customText = surveyAnswer?.customText,
//    )
}


