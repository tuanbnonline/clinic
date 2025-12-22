package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.util.*

@Entity
@Table(schema = "system", name = "sys_pharma_category")
class PharmaCategory(
    var pharmaTypeId: UUID? = null,
) : ACategory(), ICategoryCanDelete