package vn.vietlife.adminservice.business.auth.entity

import jakarta.persistence.*
import java.util.*

@Entity
@Table(name = "sys_user_role_menu_action")
data class UserRoleMenuAction(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,
    val userId: UUID,
    val roleId: UUID,
    val menuId: UUID,
    val action: String,
)