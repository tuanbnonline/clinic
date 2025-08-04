package vn.vietlife.adminservice.business.auth.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.auth.service.PermissionService
import vn.vietlife.adminservice.business.auth.service.UserRolePermissionService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/permissions")
class PermissionController(
    private val permissionService: PermissionService,
    private val userRolePermissionService: UserRolePermissionService
) {
    @GetMapping("active")
    fun getAllActive() = BaseResponse(permissionService.getAllActive())

    @GetMapping("user/{userId}")
    fun getUserPermission(@PathVariable userId: Long) = BaseResponse(userRolePermissionService.getByUser(userId))

    @PostMapping("role-menu-actions")
    fun saveRoleMenuAction(roleId: Long, @RequestBody menuActions: Map<Long, List<String>>) =
        BaseResponse(permissionService.saveRoleMenuAction(roleId, menuActions))

    @GetMapping("role-menu-actions")
    fun getRoleMenuAction(roleId: Long) =
        BaseResponse(permissionService.getRoleMenuAction(roleId))

    @GetMapping("user-role-menu-actions")
    fun getUserRoleMenuAction(userId: Long) =
        BaseResponse(permissionService.getUserRoleMenuAction(userId))

    @GetMapping("user-menu-actions")
    fun getUserRoleMenuAction(userId: Long, menuId: Long) =
        BaseResponse(permissionService.getUserRoleMenuAction(userId, menuId))
}