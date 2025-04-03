package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "sys_role")
class Role(
    var siteId: Long? = null,
) : ACategory(), ICategoryCanDelete {
}