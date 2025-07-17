package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Menu
import vn.vietlife.adminservice.business.category.entity.MenuGroup
import vn.vietlife.adminservice.business.category.entity.Permission

data class MenuDTO(
var id: Long? = null,
var code: String? = null,
var name: String? = null,
var description: String? = null,
var isActive: Boolean? = true,
var orderNum: Int? = 0,
var menuGroupId: Long? = null,
var parentId: Long? = null,
var icon: String? = null,
var path: String? = null,
var treePath: String? = null,

var menuGroupOrder: Int? = null,
var menuGroupName: String? = null,
var parentName: String? = null,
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
        menuGroupOrder = menuGroup?.orderNum,
        menuGroupName = menuGroup?.name,
        parentName = parentMenu?.name,
        permissionName = permission?.name,
    )
}