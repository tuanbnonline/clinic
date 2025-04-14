package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "sys_icd_group")
class IcdGroup(
    var icdChapterId: String? = null,
    var nameEn: String? = null,
    var rangeIcd: String? = null,
) : ACategory(), ICategoryCanDelete