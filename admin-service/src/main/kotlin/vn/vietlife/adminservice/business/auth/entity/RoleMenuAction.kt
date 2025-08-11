package vn.vietlife.adminservice.business.auth.entity

import jakarta.persistence.*

@Entity
@Table(name = "sys_role_menu_action")
data class RoleMenuAction(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    val roleId: Long,
    val menuId: Long,
    val action: String,
) {
}