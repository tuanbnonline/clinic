package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.auth.service.UserRolePermissionService
import vn.vietlife.adminservice.business.category.dto.SiteDepartmentsRoles
import vn.vietlife.adminservice.business.category.dto.request.UserAccountRequest
import vn.vietlife.adminservice.business.category.service.impl.MenuService
import vn.vietlife.adminservice.business.category.service.impl.SiteService
import vn.vietlife.adminservice.business.category.service.impl.UserService
import vn.vietlife.core.constant.user.UserStatus
import vn.vietlife.utils.feign.dto.response.UserSiteMenuFeignResponse
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/users")
class UserController(
    private val userService: UserService,
    private val siteService: SiteService,
    private val menuService: MenuService,
    private val userRolePermissionService: UserRolePermissionService
) {
    @GetMapping("/search")
    fun search(
        userTitle: String?,
        employeeName: String?,
        status: UserStatus?,
        pageable: Pageable = Pageable.unpaged()
    ) = BaseResponse(userService.search(userTitle, employeeName, status, pageable))

    @GetMapping("/active")
    fun findAllActive(status: UserStatus?) = BaseResponse(userService.getActive(status))

    @GetMapping("/{userId}")
    fun getById(@PathVariable userId: Long) = BaseResponse(userService.getById(userId))

    @PostMapping
    fun create(@RequestBody user: UserAccountRequest) = BaseResponse(userService.create(user))

    @PutMapping("/{userId}")
    fun update(@PathVariable userId: Long, @RequestBody user: UserAccountRequest) =
        BaseResponse(userService.update(userId, user))

    @DeleteMapping("/{userId}")
    fun delete(@PathVariable userId: Long) = BaseResponse(userService.delete(userId))

    @GetMapping("/{userId}/site-departments-roles")
    fun getUserSiteDepartmentsRoles(@PathVariable userId: Long) =
        BaseResponse(userService.getUserSiteDepartmentsRoles(userId))

    @PostMapping("/{userId}/site-departments-roles")
    fun saveUserSiteDepartmentsRoles(
        @PathVariable userId: Long,
        @RequestBody siteDepartmentsRoles: SiteDepartmentsRoles
    ) = BaseResponse(userService.saveUserSiteDepartmentsRoles(userId, siteDepartmentsRoles))

    @GetMapping("/{userId}/permissions")
    fun getUserPermissions(@PathVariable userId: Long) = BaseResponse(userRolePermissionService.getByUser(userId))

    @GetMapping("/permissions")
    fun getUserPermissions() = BaseResponse(userRolePermissionService.getByUser(null))

    @GetMapping("/{userId}/site-menus/{siteId}")
    fun getUserSiteMenus(@PathVariable userId: Long, @PathVariable siteId: Long): BaseResponse {
        val siteCode = siteService.getById(siteId)?.code
        val menus = menuService.getUserMenus(siteId, userId)

        return BaseResponse(UserSiteMenuFeignResponse(siteCode, menus.map { it.toMenuFeignResponse() }))
    }
}