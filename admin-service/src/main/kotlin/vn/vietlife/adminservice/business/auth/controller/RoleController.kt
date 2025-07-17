package vn.vietlife.adminservice.business.auth.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.auth.service.RolePermissionService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/roles")
class RoleController(private val rolePermissionService: RolePermissionService) {
    @GetMapping("/{roleId}/permissions")
    fun getByRoleId(@PathVariable roleId: Long) = BaseResponse(rolePermissionService.getByRoleId(roleId))

    @PostMapping("/{roleId}/permissions")
    fun saveRolePermissions(@PathVariable roleId: Long, @RequestBody permissionIds: List<Long>) =
        BaseResponse(rolePermissionService.saveRolePermissions(roleId, permissionIds))
}