package vn.vietlife.adminservice.business.auth.entity

import jakarta.persistence.*
import java.util.*

@Entity
@Table(schema = "system", name = "sys_role_menu_action")
data class RoleMenuAction(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,
    val roleId: UUID,
    val menuId: UUID,
    val actionId: UUID,
)