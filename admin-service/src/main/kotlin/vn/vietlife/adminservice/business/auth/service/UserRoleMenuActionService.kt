package vn.vietlife.adminservice.business.auth.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.auth.entity.UserRoleMenuAction
import vn.vietlife.adminservice.business.auth.repository.PermissionRepository
import vn.vietlife.adminservice.business.auth.repository.ResourceRepository
import vn.vietlife.adminservice.business.auth.repository.RolePermissionRepository
import vn.vietlife.adminservice.business.auth.repository.UserRoleMenuActionRepository
import vn.vietlife.adminservice.business.category.repository.MenuRepository
import vn.vietlife.adminservice.business.category.repository.UserRoleRepository
import java.util.*

@Service
class UserRoleMenuActionService(
    private val userRoleMenuActionRepository: UserRoleMenuActionRepository,
    private val userRoleRepository: UserRoleRepository,
    private val rolePermissionRepository: RolePermissionRepository,
    private val permissionRepository: PermissionRepository,
    private val resourceRepository: ResourceRepository,
    private val menuRepository: MenuRepository
) {
    @Transactional
    fun syncUserRoleMenuActions() {
        // 1️⃣ Lấy dữ liệu gốc từ các bảng
        val userRoles = userRoleRepository.findAll()
        val rolePermissions = rolePermissionRepository.findAll()
        val permissions = permissionRepository.findAllActive().associateBy { it.id }
        val resources = resourceRepository.findByIsActiveTrueAndIsDeletedFalse().associateBy { it.id }
        val menus =
            menuRepository.findByIsActiveTrueAndIsDeletedFalse().groupBy { it.resourceId } // resourceId → list<Menu>

        val baselineKeys = mutableSetOf<UserRoleMenuActionKey>()

        // 2️⃣ Sinh baseline (tập quyền nên có) từ quan hệ user-role-permission-resource-menu
        userRoles.forEach userLoop@{ ur ->
            val rolePerms = rolePermissions.filter { it.id.roleId == ur.roleId }

            rolePerms.forEach rolePermissionLoop@{ rp ->
                val perm = permissions[rp.id.permissionId] ?: return@rolePermissionLoop
                val res = resources[perm.resourceId] ?: return@rolePermissionLoop
                val relatedMenus = menus[res.id] ?: return@rolePermissionLoop

                relatedMenus.forEach { menu ->
                    baselineKeys.add(
                        UserRoleMenuActionKey(
                            userId = ur.userId!!,
                            roleId = ur.roleId!!,
                            menuId = menu.id!!,
                            actionId = perm.actionId!!
                        )
                    )
                }
            }
        }

        // 3️⃣ Lấy dữ liệu hiện tại trong DB
        val existingGrouped = userRoleMenuActionRepository.findAll()
            .groupBy { UserRoleMenuActionKey(it.userId, it.roleId, it.menuId, it.actionId) }

        val toInsert = mutableListOf<UserRoleMenuAction>()
        val toUpdate = mutableListOf<UserRoleMenuAction>()

        // 4️⃣ Thêm mới hoặc bật lại các quyền có trong baseline
        baselineKeys.forEach { key ->
            val existingEntries = existingGrouped[key] ?: emptyList()
            val activeEntry = existingEntries.find { it.isActive && !it.isCustom }

            if (activeEntry == null) {
                // ❗Chưa có quyền này → thêm mới
                toInsert.add(
                    UserRoleMenuAction(
                        userId = key.userId,
                        roleId = key.roleId,
                        menuId = key.menuId,
                        actionId = key.actionId,
                        isActive = true,
                        isCustom = false
                    )
                )
            } else {
                // ✅ Nếu đã có quyền nhưng đang bị tắt thì bật lại
                existingEntries
                    .filter { !it.isActive && !it.isCustom }
                    .forEach {
                        it.isActive = true
                        toUpdate.add(it)
                    }
            }
        }

        // 5️⃣ Vô hiệu hóa quyền không còn tồn tại trong baseline
        existingGrouped.forEach { (key, entries) ->
            if (!baselineKeys.contains(key)) {
                entries
                    .filter { it.isActive && !it.isCustom }
                    .forEach {
                        it.isActive = false
                        toUpdate.add(it)
                    }
            }
        }

        // 6️⃣ Lưu thay đổi vào DB
        if (toInsert.isNotEmpty()) userRoleMenuActionRepository.saveAll(toInsert)
        if (toUpdate.isNotEmpty()) userRoleMenuActionRepository.saveAll(toUpdate)
    }

    // helper key để so sánh
    data class UserRoleMenuActionKey(
        val userId: UUID,
        val roleId: UUID,
        val menuId: UUID,
        val actionId: UUID
    )


}