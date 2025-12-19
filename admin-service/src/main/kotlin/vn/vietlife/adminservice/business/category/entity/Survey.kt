package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.sercurity.resource.ResourceDef
import java.util.*

@ResourceDef(code = "SURVEY", name = "Khảo sát")
@Entity
@Table(schema = "system", name = "sys_survey")
class Survey(
    var surveyTypeId: UUID? = null,
    var empCreatedId: UUID? = null,
) : ACategory(), ICategoryCanDelete
