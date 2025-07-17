package vn.vietlife.adminservice.business.auth.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.adminservice.business.category.entity.ACategory
import vn.vietlife.adminservice.business.category.entity.ICategoryCanDelete

@Entity
@Table(name = "sys_role")
class Role(
    var siteId: Long? = null,
) : ACategory(), ICategoryCanDelete {
}