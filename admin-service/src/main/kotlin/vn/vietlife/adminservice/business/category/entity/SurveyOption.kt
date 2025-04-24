package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "sys_survey_option")
class SurveyOption(
    var questionId: Long? = null,
    var label: String? = null,
    var content: String? = null,
    var allowCustom: Boolean? = false,
    id: Long? = null,
) : ACategory(id = id), ICategoryCanDelete
