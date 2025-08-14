package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(name = "sys_survey_answer")
class SurveyAnswer(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    override var id: UUID? = null,

    var surveyResponseId: UUID? = null,
    var questionId: UUID? = null,
    var optionId: UUID? = null,
    var customText: String? = null,
    override var isDeleted: Boolean? = false,
) : BaseEntity(), ICategoryCanDelete {
}