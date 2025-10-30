package vn.vietlife.adminservice.business.auth.service

import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.auth.entity.RolePermission
import vn.vietlife.adminservice.business.auth.entity.id.RolePermissionId
import vn.vietlife.adminservice.business.auth.repository.RolePermissionRepository
import java.util.*

@Service
class RolePermissionService(
    private val rolePermissionRepository: RolePermissionRepository,
    private val userRoleMenuActionService: UserRoleMenuActionService
) {
    fun getByRoleId(roleId: UUID) = rolePermissionRepository.findByIdRoleId(roleId).map { it.id.permissionId }

    fun saveRolePermissions(roleId: UUID, permissionIds: List<UUID>): List<RolePermission> {
        val savedRolePermissions = rolePermissionRepository.findByIdRoleId(roleId)
        rolePermissionRepository.deleteAll(savedRolePermissions)

        val rolePermissions =
            rolePermissionRepository.saveAll(permissionIds.map { RolePermission(RolePermissionId(roleId, it)) })

        userRoleMenuActionService.syncUserRoleMenuActions()

        return rolePermissions
    }
}
