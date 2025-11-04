package vn.vietlife.utils.feign.dto.response

import java.util.*


data class UserSiteMenuFeignResponse(
    val siteCode: String? = null,
    val menus: List<MenuFeignResponse>? = listOf(),
)

data class MenuFeignResponse(
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var orderNum: Int? = 0,
    var menuGroupId: UUID? = null,
    var parentId: UUID? = null,
    var icon: String? = null,
    var path: String? = null,
    var treePath: String? = null,
    val permissionId: UUID? = null,
    val component: String? = null,
    val showSidebar: Boolean? = null,
    val redirectToPath: String? = null,


    var menuGroupOrder: Int? = null,
    var menuGroupName: String? = null,
    var menuGroupIcon: String? = null,
    var permissionCode: String? = null,
    var permissionName: String? = null,
)

