package vn.vietlife.outpatientservice.business.survey.entity

import vn.vietlife.utils.audit.BaseEntity
import java.util.*

//@Entity
//@Table(name = "hms_survey_answer")
class SurveyAnswerEntity(
    var surveyResponseId: UUID? = null,
    var questionId: UUID? = null,
    var optionId: UUID? = null,
    var customText: String? = null,
) : BaseEntity() {
}