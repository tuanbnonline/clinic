package vn.vietlife.sercurity.dto

import vn.vietlife.sercurity.Action
import java.util.*

class ActionProjection(
    val id: UUID,
    val code: String,
)

class VerifyActionParam(
    val userId: UUID,
    val menuId: UUID,
    val siteId: UUID,
    val staticActions: Set<String>,
    val strict: Boolean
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
    var actionId: UUID? = null
)

class UserMenu(
    val userId: UUID,
    val menuId: UUID
)

class UserMenuActionProjection(
    var id: UUID? = null,
    var userId: UUID? = null,
    var roleId: UUID? = null,
    var menuId: UUID? = null,
    var actionId: UUID? = null
)
