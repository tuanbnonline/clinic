package vn.vietlife.adminservice.business.auth.entity

import jakarta.persistence.EmbeddedId
import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.adminservice.business.auth.entity.id.RoleMenuId

@Entity
@Table(schema = "system", name = "sys_role_menu")
class RoleMenu(
    @EmbeddedId
    val id: RoleMenuId,
)