package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "sys_icd_chapter")
class IcdChapter(
    var nameEn: String? = null,
    var rangeIcdGroup: String? = null,
) : ACategory(), ICategoryCanDelete