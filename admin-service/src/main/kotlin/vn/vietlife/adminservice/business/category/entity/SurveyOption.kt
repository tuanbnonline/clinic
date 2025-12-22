package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.util.*

@Entity
@Table(schema = "system", name = "sys_survey_option")
class SurveyOption(
    var questionId: UUID? = null,
    var label: String? = null,
    var content: String? = null,
    var isCustom: Boolean? = false,
    id: UUID? = null,
) : ACategory(id = id), ICategoryCanDelete
