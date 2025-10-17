package vn.vietlife.adminservice.business.auth.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.auth.entity.UserRoleMenuAction
import vn.vietlife.adminservice.business.auth.repository.PermissionRepository
import vn.vietlife.adminservice.business.auth.repository.ResourceRepository
import vn.vietlife.adminservice.business.auth.repository.RolePermissionRepository
import vn.vietlife.adminservice.business.auth.repository.UserRoleMenuActionRepository
import vn.vietlife.adminservice.business.category.repository.UserRoleRepository
import java.util.*

@Service
class UserRoleMenuActionService(
    private val userRoleMenuActionRepository: UserRoleMenuActionRepository,
    private val userRoleRepository: UserRoleRepository,
    private val rolePermissionRepository: RolePermissionRepository,
    private val permissionRepository: PermissionRepository,
    private val resourceRepository: ResourceRepository
) {
    @Transactional
    fun syncUserRoleMenuActions() {
        // 1. Lấy baseline từ user-role → role-permission → permission → resource
        val userRoles = userRoleRepository.findAll()
        val rolePermissions = rolePermissionRepository.findAll()
        val permissions = permissionRepository.findAll().associateBy { it.id }
        val resources = resourceRepository.findAll().associateBy { it.id }

        val baseline = mutableListOf<SysUserRoleMenuActionKey>() // key = userId-roleId-menuId-action

        userRoles.forEach userLoop@{ ur ->
            val rolePerms = rolePermissions.filter { it.roleId == ur.roleId }
            rolePerms.forEach rolePermissionLoop@{ rp ->
                val perm = permissions[rp.permissionId] ?: return@rolePermissionLoop
                val res = resources[perm.resourceId] ?: return@rolePermissionLoop

                baseline.add(
                    SysUserRoleMenuActionKey(
                        userId = ur.userId!!,
                        roleId = ur.roleId!!,
                        menuId = res.id!!,
                        actionId = perm.actionId!!
                    )
                )
            }
        }

        // 2. Lấy dữ liệu hiện tại trong bảng sys_user_role_menu_action
        val existing = userRoleMenuActionRepository.findAll()
            .associateBy { SysUserRoleMenuActionKey(it.userId, it.roleId, it.menuId, it.actionId) }

        val toInsert = mutableListOf<UserRoleMenuAction>()
        val toUpdate = mutableListOf<UserRoleMenuAction>()

        // 3. Merge baseline với existing
        baseline.forEach { key ->
            val existingEntry = existing[key]
            if (existingEntry == null) {
                // quyền mới → insert
                toInsert.add(
                    UserRoleMenuAction(
                        id = UUID.randomUUID(),
                        userId = key.userId,
                        roleId = key.roleId,
                        menuId = key.menuId,
                        actionId = key.actionId,
                        isActive = true,
                        isCustom = false
                    )
                )
            } else {
                // nếu đã có, mà bị inactive do custom → giữ nguyên
                if (!existingEntry.isActive && existingEntry.isCustom) {
                    // skip
                } else if (!existingEntry.isActive) {
                    existingEntry.isActive = true
                    toUpdate.add(existingEntry)
                }
            }
        }

        // 4. Lưu thay đổi
        if (toInsert.isNotEmpty()) userRoleMenuActionRepository.saveAll(toInsert)
        if (toUpdate.isNotEmpty()) userRoleMenuActionRepository.saveAll(toUpdate)
    }

    // helper key để so sánh
    data class SysUserRoleMenuActionKey(
        val userId: UUID,
        val roleId: UUID,
        val menuId: UUID,
        val actionId: UUID
    )
}