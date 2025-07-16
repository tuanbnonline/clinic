package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Menu
import vn.vietlife.adminservice.business.category.entity.Permission

data class MenuDTO(
    var id: Long? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var orderNum: Int? = 0,
    var parentId: Long? = null,
    var icon: String? = null,
    var path: String? = null,
    var treePath: String? = null,

    var parentName: String? = null,
    var requiredPermission: String? = null,
) {
    constructor(menu: Menu, parentMenu: Menu?, permission: Permission?) : this(
        id = menu.id,
        code = menu.code,
        name = menu.name,
        description = menu.description,
        isActive = menu.isActive,
        orderNum = menu.orderNum,
        parentId = menu.parentId,
        icon = menu.icon,
        path = menu.path,
        treePath = menu.treePath,
        parentName = parentMenu?.name,
        requiredPermission = permission?.name,
    )
}