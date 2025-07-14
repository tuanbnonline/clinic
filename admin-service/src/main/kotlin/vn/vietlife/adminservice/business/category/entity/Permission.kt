package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "sys_permission")
data class Permission(
    var actionId: Long? = null,
    var resourceId: Long? = null,
) : ACategory() {
}