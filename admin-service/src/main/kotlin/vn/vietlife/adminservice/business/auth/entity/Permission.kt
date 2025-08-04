package vn.vietlife.adminservice.business.auth.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.adminservice.business.category.entity.ACategory

@Entity
@Table(name = "sys_permission")
data class Permission(
    var actionId: Long? = null,
    var resourceId: Long? = null,
) : ACategory() {
}