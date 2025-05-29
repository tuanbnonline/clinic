package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "sys_survey_type")
class SurveyType(
    var protocolId: Long? = null
) : ACategory(), ICategoryCanDelete
