package vn.vietlife.utils.feign.dto.response


data class UserSiteMenuFeignResponse(
    val siteCode: String? = null,
    val menus: List<MenuFeignResponse>? = listOf(),
)

data class MenuFeignResponse(
    var id: Long? = null,
    var code: String? = null,
    var name: String? = null,
    var orderNum: Int? = 0,
    var menuGroupId: Long? = null,
    var parentId: Long? = null,
    var icon: String? = null,
    var path: String? = null,
    var treePath: String? = null,
    val permissionId: Long? = null,
    val component: String? = null,
    val showSidebar: Boolean? = null,

    var menuGroupOrder: Int? = null,
    var menuGroupName: String? = null,
    var menuGroupIcon: String? = null,
    var permissionCode: String? = null,
    var permissionName: String? = null,
)

