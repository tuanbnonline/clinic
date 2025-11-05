package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.auth.entity.Resource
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
    val component: String? = null,
    val showSidebar: Boolean? = null,
    val redirectToPath: String? = null,

    var menuGroupOrder: Int? = null,
    var menuGroupName: String? = null,
    var menuGroupIcon: String? = null,
    var parentName: String? = null,
    var resourceId: UUID? = null,
    var resourceName: String? = null,
) {
    constructor(menu: Menu, menuGroup: MenuGroup?, parentMenu: Menu?, resource: Resource?) : this(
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
        component = menu.component,
        showSidebar = menu.showSidebar,
        redirectToPath = menu.redirectToPath,
        menuGroupOrder = menuGroup?.orderNum,
        menuGroupName = menuGroup?.name,
        menuGroupIcon = menuGroup?.icon,
        parentName = parentMenu?.name,
        resourceId = resource?.id,
        resourceName = resource?.name,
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
            component = component,
            showSidebar = showSidebar,
            redirectToPath = redirectToPath,
            menuGroupOrder = menuGroupOrder,
            menuGroupName = menuGroupName,
            menuGroupIcon = menuGroupIcon,
        )
    }
}