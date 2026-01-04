package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.utils.abac.ResourceDef
import java.util.*

@ResourceDef(code = "SURVEY_TYPE", name = "Loại khảo sát")
@Entity
@Table(schema = "system", name = "sys_survey_type")
class SurveyType(
    var protocolId: UUID? = null
) : ACategory(), ICategoryCanDelete
