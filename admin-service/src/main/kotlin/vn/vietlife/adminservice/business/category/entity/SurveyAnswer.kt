package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "sys_survey_answer")
class SurveyAnswer(
    var surveyResponseId: Long? = null,
    var questionId: Long? = null,
    var optionId: Long? = null,
    var customText: String? = null,
) : ACategory(), ICategoryCanDelete {
}