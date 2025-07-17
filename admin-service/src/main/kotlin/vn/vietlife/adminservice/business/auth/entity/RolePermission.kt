package vn.vietlife.adminservice.business.auth.entity

import jakarta.persistence.*

@Entity
@Table(name = "sys_role_permission")
data class RolePermission(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var roleId: Long? = null,
    var permissionId: Long? = null,
) {
}