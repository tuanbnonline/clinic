package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.utils.abac.ResourceDef
import java.util.*

@ResourceDef(code = "PHARMA_CLASS", name = "Lớp dược")
@Entity
@Table(schema = "system", name = "sys_pharma_class")
class PharmaClass(
    var pharmaTypeId: UUID? = null,
) : ACategory(), ICategoryCanDelete