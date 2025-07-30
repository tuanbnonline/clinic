package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "sys_menu")
data class Menu(
    val icon: String? = null,
    val path: String? = null,
    val menuGroupId: Long? = null,
    var treePath: String? = null,
    val parentId: Long? = null,
    val permissionId: Long? = null,
    val component: String? = null,
    val showSidebar: Boolean? = false,
) : ACategory() {
}