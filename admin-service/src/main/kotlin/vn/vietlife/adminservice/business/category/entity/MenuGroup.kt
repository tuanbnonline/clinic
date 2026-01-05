package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.utils.abac.ResourceDef

@ResourceDef(code = "MENU_GROUP", name = "Nhóm menu")
@Entity
@Table(schema = "system", name = "sys_menu_group")
data class MenuGroup(
    var icon: String? = null,
) : ACategory()