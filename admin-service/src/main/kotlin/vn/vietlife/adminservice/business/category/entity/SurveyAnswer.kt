package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity

@Entity
@Table(name = "sys_survey_answer")
class SurveyAnswer(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    override var id: Long? = null,

    var surveyResponseId: Long? = null,
    var questionId: Long? = null,
    var optionId: Long? = null,
    var customText: String? = null,
    override var isDeleted: Boolean? = false,
) : BaseEntity(), ICategoryCanDelete {
}