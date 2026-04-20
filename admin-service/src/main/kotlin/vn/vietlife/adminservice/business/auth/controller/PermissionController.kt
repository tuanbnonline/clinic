package vn.vietlife.adminservice.business.auth.controller

//import vn.vietlife.adminservice.business.auth.service.UserRolePermissionService
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.auth.dto.request.CopyUserPermissionRequest
import vn.vietlife.adminservice.business.auth.dto.request.CustomUserPermissionRequest
import vn.vietlife.adminservice.business.auth.service.PermissionService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/permissions")
class PermissionController(
    private val permissionService: PermissionService,
//    private val userRolePermissionService: UserRolePermissionService
) {
    @GetMapping("active")
    fun getAllActive() = BaseResponse(permissionService.getAllActive())

//    @GetMapping("user/{userId}")
//    fun getUserPermission(@PathVariable userId: UUID) = BaseResponse(userRolePermissionService.getByUser(userId))

    @PostMapping("role-menu-actions")
    fun saveRoleMenuAction(roleId: UUID, @RequestBody menuActions: Map<UUID, List<String>>) =
        BaseResponse(permissionService.saveRoleMenuAction(roleId, menuActions))

    @GetMapping("role-menu-actions")
    fun getRoleMenuAction(roleId: UUID) =
        BaseResponse(permissionService.getRoleMenuActionByRole(roleId))

    @GetMapping("user-role-menu-actions")
    fun getUserRoleMenuAction(userId: UUID) =
        BaseResponse(permissionService.getUserRoleMenuAction(userId))

    @GetMapping("user-menu-actions")
    fun getUserRoleMenuAction(userId: UUID, menuId: UUID) =
        BaseResponse(permissionService.getUserRoleMenuAction(userId, menuId))
    
    /**
     * Lấy danh sách actions của user cho một resource cụ thể
     * ✅ Resource-based: Check permission theo Resource thay vì Menu
     * 
     * @param userId User ID
     * @param resourceCode Resource code (ví dụ: "USER", "ROLE")
     * @return Danh sách action codes (ví dụ: ["VIEW", "ADD", "EDIT"])
     */
    @GetMapping("user/{userId}/resource/{resourceCode}/actions")
    fun getUserResourceActions(
        @PathVariable userId: UUID,
        @PathVariable resourceCode: String
    ) = BaseResponse(permissionService.getUserResourceActions(userId, resourceCode))
    
    /**
     * Tạo/cập nhật custom permissions cho user
     * Custom permissions sẽ ghi đè default permissions từ role
     * 
     * Ví dụ:
     * - Role có permissions: VIEW, EDIT, DELETE
     * - Custom permissions: VIEW, ADD (chỉ có VIEW và ADD)
     * - Kết quả: User chỉ có VIEW và ADD (không có EDIT, DELETE từ role)
     */
    @PostMapping("custom-user-permissions")
    fun saveCustomUserPermissions(@RequestBody request: CustomUserPermissionRequest) =
        BaseResponse(permissionService.saveCustomUserPermissions(request))
    
    /**
     * Cleanup duplicate records trong sys_user_role_menu_action
     * Giữ lại 1 record cho mỗi key (userId, roleId, menuId, actionId)
     */
    @PostMapping("cleanup-duplicates")
    fun cleanupDuplicates() = BaseResponse(permissionService.cleanupDuplicates())

    @DeleteMapping("role-menu-action/{roleId}")
    fun deleteSysRoleMenuActionPermissions(@PathVariable roleId: UUID)
        = BaseResponse(permissionService.deleteSysRoleMenuActionPermissions(roleId))

    @PostMapping("user-role-menu-action/copy")
    fun copyUserPermissions(@RequestBody request: CopyUserPermissionRequest) =
        BaseResponse(permissionService.copyUserPermissions(request))

    @DeleteMapping("user-role-menu-action/{userId}")
    fun deleteUserPermissions(@PathVariable userId: UUID)
            = BaseResponse(permissionService.deleteUserPermissions(userId))
}