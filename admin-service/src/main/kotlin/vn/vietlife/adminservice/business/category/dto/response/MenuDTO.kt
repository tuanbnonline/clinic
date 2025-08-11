package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.auth.entity.Permission
import vn.vietlife.adminservice.business.category.entity.Menu
import vn.vietlife.adminservice.business.category.entity.MenuGroup
import vn.vietlife.utils.feign.dto.response.MenuFeignResponse
import java.util.*

data class MenuDTO(
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var orderNum: Int? = 0,
    var menuGroupId: UUID? = null,
    var parentId: UUID? = null,
    var icon: String? = null,
    var path: String? = null,
    var treePath: String? = null,
    val permissionId: UUID? = null,
    val component: String? = null,
    val showSidebar: Boolean? = null,

    var menuGroupOrder: Int? = null,
    var menuGroupName: String? = null,
    var menuGroupIcon: String? = null,
    var parentName: String? = null,
    var permissionCode: String? = null,
    var permissionName: String? = null,
) {
    constructor(menu: Menu, menuGroup: MenuGroup?, parentMenu: Menu?, permission: Permission?) : this(
        id = menu.id,
        code = menu.code,
        name = menu.name,
        description = menu.description,
        isActive = menu.isActive,
        orderNum = menu.orderNum,
        menuGroupId = menu.menuGroupId,
        parentId = menu.parentId,
        icon = menu.icon,
        path = menu.path,
        treePath = menu.treePath,
        permissionId = menu.permissionId,
        component = menu.component,
        showSidebar = menu.showSidebar,
        menuGroupOrder = menuGroup?.orderNum,
        menuGroupName = menuGroup?.name,
        menuGroupIcon = menuGroup?.icon,
        parentName = parentMenu?.name,
        permissionCode = permission?.code,
        permissionName = permission?.name,
    )

    fun toMenuFeignResponse(): MenuFeignResponse {
        return MenuFeignResponse(
            id = id,
            code = code,
            name = name,
            orderNum = orderNum,
            menuGroupId = menuGroupId,
            parentId = parentId,
            icon = icon,
            path = path,
            treePath = treePath,
            permissionId = permissionId,
            component = component,
            showSidebar = showSidebar,
            menuGroupOrder = menuGroupOrder,
            menuGroupName = menuGroupName,
            menuGroupIcon = menuGroupIcon,
            permissionCode = permissionCode,
            permissionName = permissionName,
        )
    }
}