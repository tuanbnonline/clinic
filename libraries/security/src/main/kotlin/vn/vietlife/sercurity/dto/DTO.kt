package vn.vietlife.sercurity.dto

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
