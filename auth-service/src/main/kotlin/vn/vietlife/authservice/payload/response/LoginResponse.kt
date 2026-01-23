package vn.vietlife.authservice.payload.response

import vn.vietlife.utils.feign.dto.response.MenuFeignResponse
import java.util.*

class LoginResponse(
    val accessToken: String,
    val refreshToken: String,
    val expireDate: Date,
    val user: UserLoginResponse,
    val menus: List<MenuFeignResponse>? = emptyList()
)

class UserLoginResponse(
    val userId: UUID,
    val username: String,
    val fullName: String? = null,
    val avatar: String? = null,
    val locale: String? = null,
    val employeeId: UUID? = null,
    val siteId: UUID? = null,
    val siteCode: String? = null,
    val siteName: String? = null,
    val departmentId: UUID? = null,
    val departmentName: String? = null,
    val storageId: UUID? = null,
    val storageName: String? = null
)