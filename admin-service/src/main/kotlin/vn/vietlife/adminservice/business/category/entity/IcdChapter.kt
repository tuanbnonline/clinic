package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.utils.abac.ResourceDef

@ResourceDef(code = "ICD_CHAPTER", name = "Chương ICD")
@Entity
@Table(schema = "system", name = "sys_icd_chapter")
class IcdChapter(
    var nameEn: String? = null,
    var rangeIcdGroup: String? = null,
) : ACategory(), ICategoryCanDelete