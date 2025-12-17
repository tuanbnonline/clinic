package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.util.*

@Entity
@Table(schema = "system", name = "sys_survey")
class Survey(
    var surveyTypeId: UUID? = null,
    var empCreatedId: UUID? = null,
) : ACategory(), ICategoryCanDelete
