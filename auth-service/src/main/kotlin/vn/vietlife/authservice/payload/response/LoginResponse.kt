package vn.vietlife.authservice.payload.response

import vn.vietlife.utils.feign.dto.response.MenuFeignResponse

class LoginResponse(
    val accessToken: String,
    val refreshToken: String,
    val user: UserLoginResponse,
    val menus: List<MenuFeignResponse>? = emptyList()
)

class UserLoginResponse(
    val userId: Long,
    val username: String,
    val fullName: String? = null,
    val avatar: String? = null,
    val locale: String? = null,
    val employeeId: Long? = null,
    val siteId: Long? = null,
    val siteCode: String? = null
)