package vn.vietlife.adminservice.business.auth.entity

import jakarta.persistence.*

@Entity
@Table(name = "sys_user_role_menu_action")
data class UserRoleMenuAction(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    val userId: Long,
    val roleId: Long,
    val menuId: Long,
    val action: String
) {
}