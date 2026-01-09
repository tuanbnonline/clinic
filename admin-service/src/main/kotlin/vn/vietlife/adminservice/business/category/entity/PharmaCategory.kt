package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.utils.abac.ResourceDef
import java.util.*

@ResourceDef(code = "PHARMA_CATEGORY", name = "Phân nhóm dược")
@Entity
@Table(schema = "system", name = "sys_pharma_category")
class PharmaCategory(
    var pharmaTypeId: UUID? = null,
) : ACategory(), ICategoryCanDelete