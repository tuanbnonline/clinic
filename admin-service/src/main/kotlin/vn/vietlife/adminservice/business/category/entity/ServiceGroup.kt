package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "sys_service_group")
class ServiceGroup(
    var typeId: Long? = null,
    var parentId: Long? = null,
) : ACategory(), ICategoryCanDelete {
}