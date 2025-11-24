package vn.vietlife.customerservice.business.surveyanswer.dto.projection

import vn.vietlife.core.constant.admin.QuestionType
import java.util.*

interface SurveyAnswerProjection {

    val surveyResponseId: UUID?

    //Câu hỏi
    val questionId: UUID?
    val questionContent: String?
    val questionType: QuestionType?

    //Trả lời
    //Options
    val optionId: UUID?
    val label: String?
    val content: String?

    //Trả lời khác
    val customText: String?
}
