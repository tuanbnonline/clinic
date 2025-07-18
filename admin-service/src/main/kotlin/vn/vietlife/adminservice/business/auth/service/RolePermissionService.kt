package vn.vietlife.adminservice.business.auth.service

import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.auth.entity.RolePermission
import vn.vietlife.adminservice.business.auth.repository.RolePermissionRepository

@Service
class RolePermissionService(
    private val rolePermissionRepository: RolePermissionRepository
) {
    fun getByRoleId(roleId: Long) = rolePermissionRepository.findByRoleId(roleId).map { it.permissionId }

    fun saveRolePermissions(roleId: Long, permissionIds: List<Long>): List<RolePermission> {
        val savedRolePermissions = rolePermissionRepository.findByRoleId(roleId)
        rolePermissionRepository.deleteAll(savedRolePermissions)

        return rolePermissionRepository.saveAll(permissionIds.map { RolePermission(null, roleId, it) })
    }
}
