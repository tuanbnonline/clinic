package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.util.*

@Entity
@Table(schema = "system", name = "sys_icd")
class Icd(
    var icdGroupId: UUID? = null,
    var nameEn: String? = null,
    var parentId: UUID? = null,
) : ACategory(), ICategoryCanDelete