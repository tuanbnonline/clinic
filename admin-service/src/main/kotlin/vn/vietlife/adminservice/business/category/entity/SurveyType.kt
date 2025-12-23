package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.util.*

@Entity
@Table(schema = "system", name = "sys_survey_type")
class SurveyType(
    var protocolId: UUID? = null
) : ACategory(), ICategoryCanDelete
