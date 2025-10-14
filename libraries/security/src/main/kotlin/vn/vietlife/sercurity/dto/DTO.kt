package vn.vietlife.sercurity.dto

import vn.vietlife.sercurity.Action
import java.util.UUID

class VerifyActionParam(
    val userId: UUID,
    val menuId: UUID,
    val siteId: UUID,
    val staticActions: Array<out Action>,
)


class UserSiteRoleProjection(
    var id: UUID? = null,
    var userId: UUID? = null,
    var siteId: UUID? = null,
    var roleId: UUID? = null
)

class RoleMenuActionProjection(
    var id: UUID? = null,
    var roleId: UUID? = null,
    var menuId: UUID? = null,
    var action: String? = null
)
