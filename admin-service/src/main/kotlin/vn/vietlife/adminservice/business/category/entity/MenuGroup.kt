package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(schema = "system", name = "sys_menu_group")
data class MenuGroup(
    var icon: String? = null,
) : ACategory()