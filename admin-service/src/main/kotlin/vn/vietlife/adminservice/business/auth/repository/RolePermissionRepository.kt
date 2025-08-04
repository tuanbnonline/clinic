package vn.vietlife.adminservice.business.auth.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.adminservice.business.auth.entity.RolePermission


interface RolePermissionRepository : JpaRepository<RolePermission, Long> {
    fun findByRoleId(roleId: Long): List<RolePermission>
}