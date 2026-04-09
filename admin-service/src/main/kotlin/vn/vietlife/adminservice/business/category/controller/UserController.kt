package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.SiteDepartmentsStoragesRoles
import vn.vietlife.adminservice.business.category.dto.request.UserAccountRequest
import vn.vietlife.adminservice.business.category.service.impl.MenuService
import vn.vietlife.adminservice.business.category.service.impl.SiteService
import vn.vietlife.adminservice.business.category.service.impl.UserService
import vn.vietlife.core.config.Action
import vn.vietlife.core.config.Permission
import vn.vietlife.core.constant.user.UserStatus
import vn.vietlife.utils.feign.dto.response.UserSiteMenuFeignResponse
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/users")
class UserController(
    private val userService: UserService,
    private val siteService: SiteService,
    private val menuService: MenuService,
//    private val userRolePermissionService: UserRolePermissionService
) {
    @GetMapping("/search")
    @Permission(Action.VIEW)
    fun search(
        userTitle: String?,
        username: String?,
        employeeName: String?,
        status: UserStatus?,
        siteId: UUID?,
        pageable: Pageable = Pageable.unpaged()
    ) = BaseResponse(userService.search(userTitle, username, employeeName, status, siteId, pageable))


    @GetMapping("/active")
    fun findAllActive(status: UserStatus?) = BaseResponse(userService.getActive(status))

    @GetMapping("/{userId}")
    fun getById(@PathVariable userId: UUID) = BaseResponse(userService.getById(userId))

    @PostMapping
    @Permission(Action.ADD)
    fun create(@RequestBody user: UserAccountRequest) = BaseResponse(userService.create(user))

    @PutMapping("/{userId}")
    @Permission(Action.EDIT)
    fun update(@PathVariable userId: UUID, @RequestBody user: UserAccountRequest) =
        BaseResponse(userService.update(userId, user))

    @DeleteMapping("/{userId}")
    @Permission(Action.DELETE)
    fun delete(@PathVariable userId: UUID) = BaseResponse(userService.delete(userId))

    @GetMapping("/{userId}/site-departments-storages-roles")
    @Permission(Action.CONFIG)
    fun getUserSiteDepartmentsStoragesRoles(@PathVariable userId: UUID) =
        BaseResponse(userService.getUserSiteDepartmentsStoragesRoles(userId))

    @PostMapping("/{userId}/site-departments-storages-roles")
    @Permission(Action.CONFIG)
    fun saveUserSiteDepartmentsStoragesRoles(
        @PathVariable userId: UUID,
        @RequestBody siteDepartmentsStoragesRoles: SiteDepartmentsStoragesRoles
    ) = BaseResponse(userService.saveUserSiteDepartmentsStoragesRoles(userId, siteDepartmentsStoragesRoles))

//    @GetMapping("/{userId}/permissions")
//    fun getUserPermissions(@PathVariable userId: UUID) = BaseResponse(userRolePermissionService.getByUser(userId))
//
//    @GetMapping("/permissions")
//    fun getUserPermissions() = BaseResponse(userRolePermissionService.getByUser(null))

    @GetMapping("/{userId}/site-menus/{siteId}")
    fun getUserSiteMenus(@PathVariable userId: UUID, @PathVariable siteId: UUID): BaseResponse<UserSiteMenuFeignResponse> {
        val siteCode = siteService.getById(siteId)?.code
        val menus = menuService.getUserMenus(siteId, userId)

        return BaseResponse(UserSiteMenuFeignResponse(siteCode, menus.map { it.toMenuFeignResponse() }))
    }
}