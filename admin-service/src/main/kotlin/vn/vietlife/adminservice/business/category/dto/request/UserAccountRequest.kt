package vn.vietlife.adminservice.business.category.dto.request

import vn.vietlife.adminservice.business.category.entity.User
import vn.vietlife.core.constant.user.UserStatus
import vn.vietlife.core.constant.user.UserType
import java.util.*

class UserAccountRequest(
    val userTitle: String,
    val userType: UserType,
    val employeeId: UUID? = null,
    val status: UserStatus,

    val username: String? = null,
    val password: String? = null,
) {
    fun toUser(): User {
        return User(userTitle = userTitle, userType = userType, employeeId = employeeId, status = status)
    }

    fun toUserCredential(userId: UUID): Map<String, String?> {
        return mapOf("userId" to userId.toString(), "username" to username, "password" to password)
    }
}