package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.utils.abac.ResourceDef
import java.util.*

@ResourceDef(code = "ICD_GROUP", name = "Nhóm ICD")
@Entity
@Table(schema = "system", name = "sys_icd_group")
class IcdGroup(
    var icdChapterId: UUID? = null,
    var nameEn: String? = null,
    var rangeIcd: String? = null,
) : ACategory(), ICategoryCanDelete