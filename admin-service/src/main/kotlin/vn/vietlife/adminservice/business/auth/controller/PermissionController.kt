package vn.vietlife.adminservice.business.auth.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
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
}