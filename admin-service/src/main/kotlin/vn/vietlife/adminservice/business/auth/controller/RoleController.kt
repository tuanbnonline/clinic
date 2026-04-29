package vn.vietlife.adminservice.business.auth.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.auth.service.RolePermissionService
import vn.vietlife.adminservice.business.auth.service.RoleService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/roles")
class RoleController(private val rolePermissionService: RolePermissionService,
                     private val roleService: RoleService
) {
    @GetMapping("/{roleId}/permissions")
    fun getByRoleId(@PathVariable roleId: UUID) = BaseResponse(rolePermissionService.getByRoleId(roleId))

    @PostMapping("/{roleId}/permissions")
    fun saveRolePermissions(@PathVariable roleId: UUID, @RequestBody permissionIds: List<UUID>) =
        BaseResponse(rolePermissionService.saveRolePermissions(roleId, permissionIds))

    @GetMapping("/sites/{siteId}")
    fun getRoleBySiteId(@PathVariable siteId: UUID) = BaseResponse(roleService.getRoleBySiteId(siteId))

    @GetMapping("")
    fun getListRole() = BaseResponse(roleService.getListRole())
}