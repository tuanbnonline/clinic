package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "sys_group_category")
class ServiceGroup(
    var typeId: Long? = null,
    var orderNum: Long? = null
) : ACategory(), ICategoryCanDelete {
}