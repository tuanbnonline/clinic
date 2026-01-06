package vn.vietlife.adminservice.business.auth.dto.response

import vn.vietlife.adminservice.business.auth.entity.UserRoleMenuAction
import vn.vietlife.adminservice.business.category.entity.Action
import java.util.*

data class UserRoleMenuActionResponse(
    val id: UUID? = null,
    val userId: UUID,
    val roleId: UUID,
    val menuId: UUID,
    val actionId: UUID,
    val action: String?
) {
    constructor(userRoleMenuAction: UserRoleMenuAction, action: Action?) : this(
        id = userRoleMenuAction.id,
        userId = userRoleMenuAction.userId,
        roleId = userRoleMenuAction.roleId,
        menuId = userRoleMenuAction.menuId,
        actionId = userRoleMenuAction.actionId,
        action = action?.code,
    )
}