package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.utils.abac.ResourceDef
import java.util.*

@ResourceDef(code = "MENU", name = "Menu")
@Entity
@Table(schema = "system", name = "sys_menu")
data class Menu(
    val icon: String? = null,
    val path: String? = null,
    val menuGroupId: UUID? = null,
    var treePath: String? = null,
    val parentId: UUID? = null,
//    val permissionId: UUID? = null,
    var resourceId: UUID? = null,
    val component: String? = null,
    val showSidebar: Boolean? = false,
    val redirectToPath: String? = null,
) : ACategory()