package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "sys_icd")
class Icd(
    var icdGroupId: String? = null,
    var nameEn: String? = null,
    var parentId: Long? = null,
) : ACategory(), ICategoryCanDelete