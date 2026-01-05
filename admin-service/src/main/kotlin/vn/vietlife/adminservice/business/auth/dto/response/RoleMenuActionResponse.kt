package vn.vietlife.adminservice.business.auth.dto.response

import vn.vietlife.adminservice.business.auth.entity.RoleMenuAction
import vn.vietlife.adminservice.business.category.entity.Action
import java.util.*

class RoleMenuActionResponse(
    val id: UUID? = null,
    val roleId: UUID,
    val menuId: UUID,
    val actionId: UUID,
    val action: String?,
) {
    constructor(roleMenuAction: RoleMenuAction, action: Action?) : this(
        id = roleMenuAction.id,
        roleId = roleMenuAction.roleId,
        menuId = roleMenuAction.menuId,
        actionId = roleMenuAction.actionId,
        action = action?.code
    )
}