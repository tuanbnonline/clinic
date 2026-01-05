package vn.vietlife.adminservice.business.auth.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.adminservice.business.auth.entity.RolePermission
import java.util.*


interface RolePermissionRepository : JpaRepository<RolePermission, UUID> {
    fun findByIdRoleId(roleId: UUID): List<RolePermission>
    fun findByIdPermissionId(permissionId: UUID): List<RolePermission>
}