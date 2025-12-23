package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.util.*

@Entity
@Table(schema = "system", name = "sys_icd_group")
class IcdGroup(
    var icdChapterId: UUID? = null,
    var nameEn: String? = null,
    var rangeIcd: String? = null,
) : ACategory(), ICategoryCanDelete