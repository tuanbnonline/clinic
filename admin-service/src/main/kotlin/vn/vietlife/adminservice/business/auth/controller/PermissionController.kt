package vn.vietlife.adminservice.business.auth.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.auth.service.PermissionService
import vn.vietlife.adminservice.business.auth.service.UserRolePermissionService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/permissions")
class PermissionController(
    private val permissionService: PermissionService,
    private val userRolePermissionService: UserRolePermissionService
) {
    @GetMapping("active")
    fun getAllActive() = BaseResponse(permissionService.getAllActive())

    @GetMapping("user/{userId}")
    fun getUserPermission(@PathVariable userId: UUID) = BaseResponse(userRolePermissionService.getByUser(userId))

    @PostMapping("role-menu-actions")
    fun saveRoleMenuAction(roleId: UUID, @RequestBody menuActions: Map<UUID, List<String>>) =
        BaseResponse(permissionService.saveRoleMenuAction(roleId, menuActions))

    @GetMapping("role-menu-actions")
    fun getRoleMenuAction(roleId: UUID) =
        BaseResponse(permissionService.getRoleMenuAction(roleId))

    @GetMapping("user-role-menu-actions")
    fun getUserRoleMenuAction(userId: UUID) =
        BaseResponse(permissionService.getUserRoleMenuAction(userId))

    @GetMapping("user-menu-actions")
    fun getUserRoleMenuAction(userId: UUID, menuId: UUID) =
        BaseResponse(permissionService.getUserRoleMenuAction(userId, menuId))
}