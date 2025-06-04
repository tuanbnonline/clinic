package vn.vietlife.outpatientservice.business.survey.entity

import vn.vietlife.utils.audit.BaseEntity

//@Entity
//@Table(name = "hms_survey_answer")
class SurveyAnswerEntity(
    var surveyResponseId: Long? = null,
    var questionId: Long? = null,
    var optionId: Long? = null,
    var customText: String? = null,
) : BaseEntity() {
}