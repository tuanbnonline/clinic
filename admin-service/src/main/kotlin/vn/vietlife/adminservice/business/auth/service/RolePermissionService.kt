package vn.vietlife.adminservice.business.auth.service

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.auth.entity.RolePermission
import vn.vietlife.adminservice.business.auth.entity.id.RolePermissionId
import vn.vietlife.adminservice.business.auth.repository.PermissionRepository
import vn.vietlife.adminservice.business.auth.repository.ResourceRepository
import vn.vietlife.adminservice.business.auth.repository.RoleMenuActionRepository
import vn.vietlife.adminservice.business.auth.repository.RolePermissionRepository
import vn.vietlife.adminservice.business.category.repository.MenuRepository
import java.util.*

@Service
class RolePermissionService(
    private val rolePermissionRepository: RolePermissionRepository,
    private val userRoleMenuActionService: UserRoleMenuActionService,
    private val permissionRepository: PermissionRepository,
    private val resourceRepository: ResourceRepository,
    private val roleMenuActionRepository: RoleMenuActionRepository,
    private val menuRepository: MenuRepository
) {
    // Self-injection để tránh self-invocation issue với @Transactional
    @Autowired
    @Lazy
    private lateinit var self: RolePermissionService
    fun getByRoleId(roleId: UUID) = rolePermissionRepository.findByIdRoleId(roleId).map { it.id.permissionId }

    @Transactional
    fun saveRolePermissions(roleId: UUID, permissionIds: List<UUID>): List<RolePermission> {
        val savedRolePermissions = rolePermissionRepository.findByIdRoleId(roleId)
        val oldPermissionIds = savedRolePermissions.map { it.id.permissionId }.toSet()
        val newPermissionIds = permissionIds.toSet()
        
        // Tìm các Permission bị bỏ (có trong old nhưng không có trong new)
        val removedPermissionIds = oldPermissionIds - newPermissionIds
        
        // Xóa RoleMenuAction cho các Permission bị bỏ
        if (removedPermissionIds.isNotEmpty()) {
            println("[RolePermissionService] saveRolePermissions: Removing RoleMenuActions for ${removedPermissionIds.size} permission(s) that were removed from role")
            removedPermissionIds.forEach { removedPermissionId ->
                val removedPermission = permissionRepository.findById(removedPermissionId).orElse(null)
                // Chỉ xóa nếu Permission tồn tại, chưa bị xóa, và có đầy đủ thông tin
                if (removedPermission != null 
                    && removedPermission.isDeleted != true 
                    && removedPermission.isActive 
                    && removedPermission.actionId != null 
                    && removedPermission.resourceId != null) {
                    self.removeRoleMenuActionsForPermission(roleId, removedPermission)
                } else {
                    println("[RolePermissionService] saveRolePermissions: Skipping removed permission $removedPermissionId (isDeleted=${removedPermission?.isDeleted}, isActive=${removedPermission?.isActive})")
                }
            }
        }
        
        // Xóa RolePermission cũ
        rolePermissionRepository.deleteAll(savedRolePermissions)

        // Thêm RolePermission mới
        val rolePermissions =
            rolePermissionRepository.saveAll(permissionIds.map { RolePermission(RolePermissionId(roleId, it)) })

        // Sync RoleMenuAction cho từng Permission mới được gán
        // Sử dụng self-injection để gọi qua proxy và áp dụng @Transactional
        permissionIds.forEach { permissionId ->
            val permission = permissionRepository.findById(permissionId).orElse(null)
            // Chỉ sync nếu Permission tồn tại, chưa bị xóa, và có đầy đủ thông tin
            if (permission != null 
                && permission.isDeleted != true 
                && permission.isActive 
                && permission.actionId != null 
                && permission.resourceId != null) {
                self.syncRoleMenuActionsForPermission(roleId, permission)
            } else {
                println("[RolePermissionService] saveRolePermissions: Skipping permission $permissionId (isDeleted=${permission?.isDeleted}, isActive=${permission?.isActive})")
            }
        }

        // Sync UserRoleMenuAction
        userRoleMenuActionService.syncUserRoleMenuActions()

        return rolePermissions
    }

    /**
     * Sync RoleMenuAction cho một Permission cụ thể khi được gán cho Role
     */
    @Transactional
    protected fun syncRoleMenuActionsForPermission(roleId: UUID, permission: vn.vietlife.adminservice.business.auth.entity.Permission) {
        println("[RolePermissionService] syncRoleMenuActionsForPermission: roleId=$roleId, permissionId=${permission.id}, actionId=${permission.actionId}, resourceId=${permission.resourceId}")

        // Kiểm tra Resource có tồn tại không
        val resource = if (permission.resourceId != null) {
            resourceRepository.findById(permission.resourceId!!).orElse(null)
        } else {
            null
        }
        
        if (resource == null) {
            println("[RolePermissionService] syncRoleMenuActionsForPermission: Resource not found (resourceId=${permission.resourceId}), skipping")
            return
        }
        println("[RolePermissionService] syncRoleMenuActionsForPermission: Resource found - code=${resource.code}, name=${resource.name}")

        // Tìm các Menu thuộc Resource của Permission này
        val menus = menuRepository.findByIsActiveTrueAndIsDeletedFalse()
            .filter { it.resourceId == permission.resourceId }
        
        println("[RolePermissionService] syncRoleMenuActionsForPermission: Found ${menus.size} menu(s) for resourceId=${permission.resourceId} (resource: ${resource.code})")
        
        if (menus.isEmpty()) {
            println("[RolePermissionService] syncRoleMenuActionsForPermission: ⚠️ WARNING - No menus found for resourceId=${permission.resourceId} (resource: ${resource.code}). This is normal if the resource doesn't have any menus (e.g., API-only permissions). Skipping RoleMenuAction sync.")
            return
        }

        // Tạo RoleMenuAction cho các cặp (role, menu, action) và lọc bỏ các record đã tồn tại
        val toInsert = menus.mapNotNull { menu ->
            val menuId = menu.id!!
            val actionId = permission.actionId!!
            
            // Kiểm tra xem đã tồn tại chưa
            if (roleMenuActionRepository.existsByRoleIdAndMenuIdAndActionId(roleId, menuId, actionId)) {
                null // Đã tồn tại, bỏ qua
            } else {
                vn.vietlife.adminservice.business.auth.entity.RoleMenuAction(
                    id = null,
                    roleId = roleId,
                    menuId = menuId,
                    actionId = actionId
                )
            }
        }

        println("[RolePermissionService] syncRoleMenuActionsForPermission: Will insert ${toInsert.size} RoleMenuAction record(s)")

        // Lưu vào DB
        if (toInsert.isNotEmpty()) {
            val saved = roleMenuActionRepository.saveAll(toInsert)
            println("[RolePermissionService] syncRoleMenuActionsForPermission: Successfully saved ${saved.size} RoleMenuAction record(s)")
        } else {
            println("[RolePermissionService] syncRoleMenuActionsForPermission: No new records to insert (all already exist)")
        }
    }

    /**
     * Xóa RoleMenuAction khi Permission bị bỏ khỏi Role
     * Chỉ xóa RoleMenuAction của các Menu thuộc Resource của Permission này
     */
    @Transactional
    protected fun removeRoleMenuActionsForPermission(roleId: UUID, permission: vn.vietlife.adminservice.business.auth.entity.Permission) {
        println("[RolePermissionService] removeRoleMenuActionsForPermission: roleId=$roleId, permissionId=${permission.id}, actionId=${permission.actionId}, resourceId=${permission.resourceId}")

        if (permission.actionId == null || permission.resourceId == null) {
            println("[RolePermissionService] removeRoleMenuActionsForPermission: Missing actionId or resourceId, skipping")
            return
        }

        // Tìm các Menu thuộc Resource của Permission này
        val menus = menuRepository.findByIsActiveTrueAndIsDeletedFalse()
            .filter { it.resourceId == permission.resourceId }
        
        if (menus.isEmpty()) {
            println("[RolePermissionService] removeRoleMenuActionsForPermission: No menus found for resourceId=${permission.resourceId}, nothing to remove")
            return
        }

        val menuIds = menus.mapNotNull { it.id }
        println("[RolePermissionService] removeRoleMenuActionsForPermission: Found ${menuIds.size} menu(s) for resourceId=${permission.resourceId}")

        // Tìm các RoleMenuAction cần xóa (roleId, actionId, và menuId thuộc resource này)
        val toDelete = roleMenuActionRepository.findByRoleIdAndActionId(roleId, permission.actionId!!)
            .filter { it.menuId in menuIds }
        
        println("[RolePermissionService] removeRoleMenuActionsForPermission: Found ${toDelete.size} RoleMenuAction record(s) with roleId=$roleId, actionId=${permission.actionId}, and menuIds in [${menuIds.joinToString()}] to delete")

        if (toDelete.isNotEmpty()) {
            // Xóa trực tiếp bằng query để đảm bảo xóa đúng - chỉ xóa các RoleMenuAction của menus thuộc resource này
            roleMenuActionRepository.deleteByRoleIdAndActionIdAndMenuIds(roleId, permission.actionId!!, menuIds)
            println("[RolePermissionService] removeRoleMenuActionsForPermission: Successfully deleted ${toDelete.size} RoleMenuAction record(s)")
        } else {
            println("[RolePermissionService] removeRoleMenuActionsForPermission: No RoleMenuAction records found to delete")
        }
    }
}
