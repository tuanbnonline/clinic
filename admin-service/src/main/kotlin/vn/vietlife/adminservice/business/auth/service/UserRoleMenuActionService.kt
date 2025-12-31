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
        val resources = resourceRepository.findByIsActiveTrue().associateBy { it.id }
        val menus =
            menuRepository.findByIsActiveTrueAndIsDeletedFalse().groupBy { it.resourceId } // resourceId → list<Menu>

        // 2️⃣ Group baseline keys theo siteId để sync riêng từng site
        val baselineBySite = mutableMapOf<UUID, MutableSet<UserRoleMenuActionKey>>()

        // 3️⃣ Sinh baseline (tập quyền nên có) từ quan hệ user-role-permission-resource-menu
        // ✅ FIX: Xét siteId trong key để sync đúng theo từng site
        userRoles.forEach userLoop@{ ur ->
            // ✅ Chỉ sync cho user roles có siteId
            val siteId = ur.siteId ?: return@userLoop
            
            val baselineKeys = baselineBySite.getOrPut(siteId) { mutableSetOf() }
            
            val rolePerms = rolePermissions.filter { it.id.roleId == ur.roleId }

            rolePerms.forEach rolePermissionLoop@{ rp ->
                val perm = permissions[rp.id.permissionId] ?: return@rolePermissionLoop
                val res = resources[perm.resourceId] ?: return@rolePermissionLoop
                val relatedMenus = menus[res.id] ?: return@rolePermissionLoop

                relatedMenus.forEach { menu ->
                    baselineKeys.add(
                        UserRoleMenuActionKey(
                            userId = ur.userId!!,
                            siteId = siteId,  // ✅ ADD siteId
                            roleId = ur.roleId!!,
                            menuId = menu.id!!,
                            actionId = perm.actionId!!
                        )
                    )
                }
            }
        }

        // 4️⃣ Sync từng site riêng biệt
        baselineBySite.forEach { (siteId, baselineKeys) ->
            syncForSite(siteId, baselineKeys)
        }
    }

    /**
     * Sync permissions cho một site cụ thể
     * ✅ Đảm bảo không ghi đè custom permissions (isCustom=true)
     */
    private fun syncForSite(siteId: UUID, baselineKeys: Set<UserRoleMenuActionKey>) {
        // 5️⃣ Lấy dữ liệu hiện tại trong DB cho site này
        // ✅ Tối ưu: Query trực tiếp từ DB với join UserRole
        val existingForSite = userRoleMenuActionRepository.findBySiteId(siteId)
            .groupBy { 
                UserRoleMenuActionKey(
                    userId = it.userId,
                    siteId = siteId,  // Use siteId from baseline
                    roleId = it.roleId,
                    menuId = it.menuId,
                    actionId = it.actionId
                )
            }

        val toInsert = mutableListOf<UserRoleMenuAction>()
        val toUpdate = mutableListOf<UserRoleMenuAction>()

        // 6️⃣ Thêm mới hoặc bật lại các quyền có trong baseline
        baselineKeys.forEach { key ->
            val existingEntries = existingForSite[key] ?: emptyList()
            
            // ✅ Ưu tiên custom permissions: chỉ tìm non-custom entries
            val nonCustomEntries = existingEntries.filter { !it.isCustom }
            val activeEntry = nonCustomEntries.find { it.isActive }

            if (activeEntry == null) {
                // ❗Chưa có quyền này (hoặc chỉ có custom) → thêm mới default permission
                // ✅ Chỉ thêm nếu chưa có custom permission cho key này
                val hasCustom = existingEntries.any { it.isCustom }
                if (!hasCustom) {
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
                }
            } else {
                // ✅ Nếu đã có quyền default nhưng đang bị tắt thì bật lại
                nonCustomEntries
                    .filter { !it.isActive }
                    .forEach {
                        it.isActive = true
                        toUpdate.add(it)
                    }
            }
        }

        // 7️⃣ Vô hiệu hóa quyền default không còn tồn tại trong baseline
        // ✅ CHỈ disable non-custom permissions, giữ nguyên custom permissions
        existingForSite.forEach { (key, entries) ->
            if (!baselineKeys.contains(key)) {
                entries
                    .filter { it.isActive && !it.isCustom }  // ✅ Chỉ disable default permissions
                    .forEach {
                        it.isActive = false
                        toUpdate.add(it)
                    }
            }
        }

        // 8️⃣ Lưu thay đổi vào DB
        if (toInsert.isNotEmpty()) userRoleMenuActionRepository.saveAll(toInsert)
        if (toUpdate.isNotEmpty()) userRoleMenuActionRepository.saveAll(toUpdate)
    }

    // helper key để so sánh - ✅ ADD siteId
    data class UserRoleMenuActionKey(
        val userId: UUID,
        val siteId: UUID,  // ✅ ADD
        val roleId: UUID,
        val menuId: UUID,
        val actionId: UUID
    )


}