package vn.vietlife.adminservice.business.auth.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.util.*

@Entity
@Table(schema = "system", name = "sys_user_role_menu_action")
data class UserRoleMenuAction(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,
    val userId: UUID,
    val roleId: UUID,
    val menuId: UUID,
    val actionId: UUID,
    var isActive: Boolean = true,
    val isCustom: Boolean = false
)