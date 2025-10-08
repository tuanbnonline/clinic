package vn.vietlife.adminservice.business.auth.entity

import jakarta.persistence.*
import java.util.*

@Entity
@Table(name = "sys_role_permission")
data class RolePermission(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var roleId: UUID? = null,
    var permissionId: UUID? = null,
)